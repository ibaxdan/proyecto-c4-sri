package ec.edu.udla.sriant;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.udla.sriant.ant.client.AntScraperClient;
import ec.edu.udla.sriant.ant.client.AntUnavailableException;
import ec.edu.udla.sriant.ant.dto.AntLicenciaResponse;
import ec.edu.udla.sriant.ant.service.AntService;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AntServiceTest {

    @Test
    void shouldSaveToCacheOnLiveSuccessAndFallbackWhenAntFails() throws Exception {
        AntScraperClient scraperClient = mock(AntScraperClient.class);
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        ObjectMapper objectMapper = new ObjectMapper();
        AntService antService = new AntService(scraperClient, redisTemplate, objectMapper, 24);

        when(scraperClient.consultarPuntos("1710034065"))
                .thenReturn(new AntScraperClient.AntScrapedData(30, "JUAN PEREZ"));

        AntLicenciaResponse live = antService.consultarPuntosLicencia("1710034065");
        assertEquals("ANT_EN_VIVO", live.origen());
        assertFalse(live.desdeCache());
        assertTrue(live.disponible());
        assertEquals(30, live.puntos());
        verify(valueOps).set(eq("ant:licencia:1710034065"), any(String.class), eq(Duration.ofHours(24)));

        String cachedJson = objectMapper.writeValueAsString(live);
        when(scraperClient.consultarPuntos("1710034065"))
                .thenThrow(new AntUnavailableException("Timeout"));
        when(valueOps.get("ant:licencia:1710034065")).thenReturn(cachedJson);

        AntLicenciaResponse fallback = antService.consultarPuntosLicencia("1710034065");
        assertEquals("CACHE_REDIS_FALLBACK", fallback.origen());
        assertTrue(fallback.desdeCache());
        assertTrue(fallback.disponible());
        assertEquals(30, fallback.puntos());
    }

    @Test
    void shouldReturnControlledUnavailableWhenNoCacheExists() {
        AntScraperClient scraperClient = mock(AntScraperClient.class);
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        AntService antService = new AntService(scraperClient, redisTemplate, new ObjectMapper(), 24);
        when(scraperClient.consultarPuntos("1710034065"))
                .thenThrow(new AntUnavailableException("ANT caida"));
        when(valueOps.get("ant:licencia:1710034065")).thenReturn(null);

        AntLicenciaResponse res = antService.consultarPuntosLicencia("1710034065");
        assertEquals("NO_DISPONIBLE", res.origen());
        assertFalse(res.desdeCache());
        assertFalse(res.disponible());
        assertNull(res.puntos());
    }
}
