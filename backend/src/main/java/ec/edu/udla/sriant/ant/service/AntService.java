package ec.edu.udla.sriant.ant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.udla.sriant.ant.client.AntScraperClient;
import ec.edu.udla.sriant.ant.client.AntUnavailableException;
import ec.edu.udla.sriant.ant.dto.AntLicenciaResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Servicio ANT con patron Cache-Aside y Fallback sobre Upstash Redis.
 * Si la ANT responde bien, actualiza Redis y devuelve la respuesta en vivo.
 * Si la ANT falla o excede el timeout, intenta recuperar la ultima respuesta almacenada en Redis.
 */
@Service
public class AntService {

    private static final Logger log = LoggerFactory.getLogger(AntService.class);
    private static final String REDIS_KEY_PREFIX = "ant:licencia:";

    private final AntScraperClient antScraperClient;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final long cacheTtlHours;

    public AntService(
            AntScraperClient antScraperClient,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${ant.cache.ttl-hours:24}") long cacheTtlHours) {
        this.antScraperClient = antScraperClient;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.cacheTtlHours = cacheTtlHours;
    }

    public AntLicenciaResponse consultarPuntosLicencia(String rawCedula) {
        String cedula = normalizeCedula(rawCedula);
        String redisKey = REDIS_KEY_PREFIX + cedula;

        try {
            AntScraperClient.AntScrapedData scraped = antScraperClient.consultarPuntos(cedula);
            AntLicenciaResponse liveResponse = new AntLicenciaResponse(
                    cedula,
                    scraped.puntos(),
                    scraped.nombre(),
                    "ANT_EN_VIVO",
                    false,
                    true,
                    "Puntos obtenidos en vivo desde el portal web de la ANT y guardados en Upstash Redis.",
                    Instant.now().toString()
            );

            saveToCache(redisKey, liveResponse);
            return liveResponse;
        } catch (AntUnavailableException ex) {
            log.warn("Fallo consulta en vivo a la ANT para cedula {}: {}. Intentando fallback en Redis...",
                    cedula, ex.getMessage());

            Optional<AntLicenciaResponse> cachedOpt = readFromCache(redisKey);
            if (cachedOpt.isPresent()) {
                AntLicenciaResponse cached = cachedOpt.get();
                return new AntLicenciaResponse(
                        cached.cedula(),
                        cached.puntos(),
                        cached.nombre(),
                        "CACHE_REDIS_FALLBACK",
                        true,
                        true,
                        "Portal ANT no disponible o lento. Mostrando ultimo valor guardado en Upstash Redis (fecha original: "
                                + cached.fechaConsulta() + ").",
                        cached.fechaConsulta()
                );
            }

            return new AntLicenciaResponse(
                    cedula,
                    null,
                    null,
                    "NO_DISPONIBLE",
                    false,
                    false,
                    "El portal de la ANT no esta disponible en este momento y no existe informacion previa en cache Redis para esta cedula.",
                    Instant.now().toString()
            );
        }
    }

    private void saveToCache(String key, AntLicenciaResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            redisTemplate.opsForValue().set(key, json, Duration.ofHours(cacheTtlHours));
            log.info("Respuesta ANT guardada en Upstash Redis bajo la clave {}", key);
        } catch (Exception ex) {
            log.warn("No se pudo guardar la respuesta ANT en Upstash Redis ({}): {}", key, ex.getMessage());
        }
    }

    private Optional<AntLicenciaResponse> readFromCache(String key) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null || json.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, AntLicenciaResponse.class));
        } catch (Exception ex) {
            log.warn("Error leyendo cache Redis para {}: {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    private String normalizeCedula(String rawCedula) {
        if (rawCedula == null) {
            throw new IllegalArgumentException("El numero de cedula es obligatorio.");
        }
        String clean = rawCedula.trim().replaceAll("\\s+", "");
        if (clean.matches("\\d{13}")) {
            clean = clean.substring(0, 10);
        }
        if (!clean.matches("\\d{10}")) {
            throw new IllegalArgumentException("La cedula debe contener 10 digitos numericos.");
        }
        return clean;
    }
}
