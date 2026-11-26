package ec.edu.udla.sriant.sri.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.udla.sriant.sri.dto.RubroMatriculaDto;
import ec.edu.udla.sriant.sri.dto.VehiculoResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Cliente HTTP para consumir los 5 endpoints REST publicos del SRI (Catastro y Matriculacion Vehicular).
 */
@Component
public class SriApiClient {

    private static final Logger log = LoggerFactory.getLogger(SriApiClient.class);

    private static final String SRI_CATASTRO_BASE =
            "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente";
    private static final String SRI_VEHICULO_BASE =
            "https://srienlinea.sri.gob.ec/sri-matriculacion-vehicular-recaudacion-servicio-internet/rest";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public SriApiClient(RestClient sriRestClient, ObjectMapper objectMapper) {
        this.restClient = sriRestClient;
        this.objectMapper = objectMapper;
    }

    public boolean existePorNumeroRuc(String ruc) {
        URI uri = URI.create(SRI_CATASTRO_BASE + "/existePorNumeroRuc?numeroRuc=" + ruc);
        String body = fetchRaw(uri, "existePorNumeroRuc");
        return parseBooleanResponse(body);
    }

    public Optional<JsonNode> obtenerPorNumerosRuc(String ruc) {
        URI uri = URI.create(SRI_CATASTRO_BASE + "/obtenerPorNumerosRuc?&ruc=" + ruc);
        String body = fetchRaw(uri, "obtenerPorNumerosRuc");
        if (body == null || body.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            if (root.isArray()) {
                return root.isEmpty() ? Optional.empty() : Optional.of(root.get(0));
            }
            return root.isObject() && !root.isEmpty() ? Optional.of(root) : Optional.empty();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo interpretar la respuesta de contribuyente del SRI.", ex);
        }
    }

    public boolean existePorNumeroPlaca(String placa) {
        URI uri = URI.create(SRI_VEHICULO_BASE + "/BaseVehiculo/existePorNumeroPlaca?numeroPlaca=" + placa);
        String body = fetchRaw(uri, "existePorNumeroPlaca");
        return parsePlacaExistsResponse(body);
    }

    public Optional<VehiculoResponse> obtenerPorPlaca(String placa) {
        URI uri = URI.create(SRI_VEHICULO_BASE
                + "/BaseVehiculo/obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn?numeroPlacaCampvCpn=" + placa);
        String body = fetchRaw(uri, "obtenerPorNumeroPlaca");
        if (body == null || body.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode node = root.isArray() ? (root.isEmpty() ? null : root.get(0)) : root;
            if (node == null || node.isNull() || node.isEmpty()) {
                return Optional.empty();
            }

            VehiculoResponse response = new VehiculoResponse(
                    firstText(node, "codigoVehiculo", "codigoVehiculoSiat"),
                    firstText(node, "numeroPlaca", "placa"),
                    firstText(node, "numeroCamvCpn", "camvCpn"),
                    firstText(node, "descripcionMarca", "marca"),
                    firstText(node, "descripcionModelo", "modelo"),
                    firstText(node, "anioAuto", "anioModelo", "anio"),
                    firstText(node, "cilindraje"),
                    firstText(node, "nombreClase", "clase", "descripcionClase"),
                    firstText(node, "descripcionServicio", "servicio"),
                    firstText(node, "colorVehiculo1", "color1", "color"),
                    firstText(node, "descripcionPais", "paisFabricacion"),
                    firstText(node, "ultimoAnioPagado"),
                    node
            );
            return Optional.of(response);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo interpretar la informacion del vehiculo desde el SRI.", ex);
        }
    }

    public List<RubroMatriculaDto> obtenerRubrosPorCodigoVehiculo(String codigoVehiculo) {
        URI uri = URI.create(SRI_VEHICULO_BASE
                + "/ConsultaRubros/obtenerPorCodigoVehiculo?codigoVehiculo=" + codigoVehiculo);
        String body = fetchRaw(uri, "obtenerPorCodigoVehiculo");
        if (body == null || body.isBlank()) {
            return List.of();
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            List<RubroMatriculaDto> rubros = new ArrayList<>();
            if (root.isArray()) {
                for (JsonNode item : root) {
                    rubros.add(mapRubro(item));
                }
            } else if (root.isObject() && !root.isEmpty()) {
                rubros.add(mapRubro(root));
            }
            return rubros;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudieron interpretar los rubros de matricula desde el SRI.", ex);
        }
    }

    private RubroMatriculaDto mapRubro(JsonNode item) {
        return new RubroMatriculaDto(
                firstText(item, "codigoRubro", "codigo"),
                firstText(item, "descripcionRubro", "descripcion", "nombreRubro", "nombre"),
                firstText(item, "tipoComponente", "componente", "beneficiario"),
                firstText(item, "anioDesde", "anioInicio"),
                firstText(item, "anioHasta", "anioFin"),
                firstDecimal(item, "valorRubro", "valor", "total", "monto")
        );
    }

    private String fetchRaw(URI uri, String operationName) {
        try {
            log.debug("Consultando SRI [{}]: {}", operationName, uri);
            return restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        } catch (Exception ex) {
            log.warn("Error consultando SRI [{}]: {}", operationName, ex.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio del SRI (" + operationName + "): "
                    + ex.getMessage(), ex);
        }
    }

    private boolean parseBooleanResponse(String body) {
        if (body == null) {
            return false;
        }
        String trimmed = body.trim().replace("\"", "");
        return "true".equalsIgnoreCase(trimmed);
    }

    private boolean parsePlacaExistsResponse(String body) {
        if (body == null || body.isBlank()) {
            return false;
        }
        if (parseBooleanResponse(body)) {
            return true;
        }
        try {
            JsonNode node = objectMapper.readTree(body);
            if (node.isBoolean()) {
                return node.asBoolean();
            }
            if (node.isObject()) {
                JsonNode existeNode = node.get("existe");
                if (existeNode != null && existeNode.isBoolean()) {
                    return existeNode.asBoolean();
                }
                String mensaje = firstText(node, "mensaje", "message");
                if (mensaje != null) {
                    String lower = mensaje.toLowerCase();
                    return lower.contains("existe") && !lower.contains("no existe");
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public static String firstText(JsonNode node, String... keys) {
        if (node == null || node.isNull()) {
            return null;
        }
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child != null && !child.isNull() && !child.asText().isBlank()) {
                return child.asText();
            }
        }
        return null;
    }

    private BigDecimal firstDecimal(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child != null && !child.isNull()) {
                try {
                    if (child.isNumber()) {
                        return child.decimalValue();
                    }
                    String text = child.asText().trim();
                    if (!text.isEmpty()) {
                        return new BigDecimal(text);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
