package ec.edu.udla.sriant.ant.client;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cliente de web scraping con Jsoup para consultar puntos de licencia en el portal de la ANT.
 */
@Component
public class AntScraperClient {

    private static final Logger log = LoggerFactory.getLogger(AntScraperClient.class);

    private static final String ANT_URL_TEMPLATE =
            "https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp"
                    + "?ps_tipo_identificacion=CED&ps_identificacion=%s&ps_placa=";

    private static final Pattern PUNTOS_PATTERN =
            Pattern.compile("(?i)puntos(?:\\s+de\\s+licencia)?\\s*[:\\-]?\\s*(\\d{1,2})\\b");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b(\\d{1,2})\\b");

    private final int timeoutMs;

    public AntScraperClient(@Value("${ant.scraper.timeout-ms:6000}") int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public AntScrapedData consultarPuntos(String cedula) {
        String url = String.format(ANT_URL_TEMPLATE, cedula);
        try {
            log.debug("Consultando portal ANT (timeout={}ms): {}", timeoutMs, url);
            Connection.Response response = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                            + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                    .referrer("https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_criterio_consulta.jsp")
                    .timeout(timeoutMs)
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .execute();

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AntUnavailableException("El portal de la ANT respondio con estado HTTP "
                        + response.statusCode());
            }

            Document doc = response.parse();
            String fullText = doc.text();
            if (fullText == null || fullText.isBlank()) {
                throw new AntUnavailableException("El portal de la ANT devolvio una respuesta vacia.");
            }

            Integer puntos = extractPuntos(doc, fullText);
            if (puntos == null) {
                throw new AntUnavailableException(
                        "La pagina de la ANT no contiene los puntos de licencia esperados o esta en mantenimiento.");
            }

            String nombre = extractNombre(doc);
            return new AntScrapedData(puntos, nombre);
        } catch (AntUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AntUnavailableException("Error o timeout al consultar el portal ANT: " + ex.getMessage(), ex);
        }
    }

    private Integer extractPuntos(Document doc, String fullText) {
        // Estrategia 1: buscar celdas/etiquetas de tabla con texto "Puntos"
        Elements candidates = doc.select("td, th, span, div, label, p, strong");
        for (Element el : candidates) {
            String text = el.ownText().trim();
            if (text.toLowerCase().contains("puntos")) {
                Integer fromOwn = matchPuntos(el.text());
                if (fromOwn != null) {
                    return fromOwn;
                }
                Element next = el.nextElementSibling();
                if (next != null) {
                    Integer fromSibling = matchValidPointsNumber(next.text());
                    if (fromSibling != null) {
                        return fromSibling;
                    }
                }
            }
        }

        // Estrategia 2: regex sobre el texto completo normalizado
        return matchPuntos(fullText);
    }

    private Integer matchPuntos(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = PUNTOS_PATTERN.matcher(text);
        if (matcher.find()) {
            int val = Integer.parseInt(matcher.group(1));
            if (val >= 0 && val <= 30) {
                return val;
            }
        }
        return null;
    }

    private Integer matchValidPointsNumber(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = NUMBER_PATTERN.matcher(text.trim());
        if (matcher.find()) {
            int val = Integer.parseInt(matcher.group(1));
            if (val >= 0 && val <= 30) {
                return val;
            }
        }
        return null;
    }

    private String extractNombre(Document doc) {
        Elements rows = doc.select("tr");
        for (Element row : rows) {
            String rowText = row.text();
            if (rowText.toLowerCase().contains("nombre") || rowText.toLowerCase().contains("conductor")) {
                Elements cells = row.select("td");
                if (cells.size() >= 2) {
                    String value = cells.get(1).text().trim();
                    if (!value.isEmpty() && !value.toLowerCase().contains("nombre")) {
                        return value;
                    }
                }
            }
        }
        return null;
    }

    public record AntScrapedData(Integer puntos, String nombre) {
    }
}
