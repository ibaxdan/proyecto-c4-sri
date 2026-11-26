package ec.edu.udla.sriant.sri.service;

import com.fasterxml.jackson.databind.JsonNode;
import ec.edu.udla.sriant.sri.client.SriApiClient;
import ec.edu.udla.sriant.sri.dto.ContribuyenteResponse;
import ec.edu.udla.sriant.sri.dto.RubroMatriculaDto;
import ec.edu.udla.sriant.sri.dto.VehiculoMatriculaResponse;
import ec.edu.udla.sriant.sri.dto.VehiculoResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Logica de negocio del modulo SRI: validacion de contribuyente persona natural y consulta vehicular.
 */
@Service
public class SriService {

    private final SriApiClient sriApiClient;

    public SriService(SriApiClient sriApiClient) {
        this.sriApiClient = sriApiClient;
    }

    public ContribuyenteResponse consultarContribuyente(String rawRuc) {
        String ruc = normalizeRuc(rawRuc);
        String cedula = ruc.substring(0, 10);

        boolean existe = sriApiClient.existePorNumeroRuc(ruc);
        if (!existe) {
            return new ContribuyenteResponse(
                    ruc, cedula, false, false,
                    null, null, null, null, null, null,
                    "El RUC ingresado no se encuentra registrado como contribuyente en el SRI.",
                    null
            );
        }

        Optional<JsonNode> detalleOpt = sriApiClient.obtenerPorNumerosRuc(ruc);
        if (detalleOpt.isEmpty()) {
            return new ContribuyenteResponse(
                    ruc, cedula, true, false,
                    null, null, null, null, null, null,
                    "El contribuyente existe en el SRI, pero no se pudo obtener su informacion detallada.",
                    null
            );
        }

        JsonNode data = detalleOpt.get();
        String tipoContribuyente = SriApiClient.firstText(data, "tipoContribuyente");
        boolean esPersonaNatural = tipoContribuyente != null
                && tipoContribuyente.toUpperCase(Locale.ROOT).contains("PERSONA NATURAL");

        String mensaje = esPersonaNatural
                ? "Contribuyente valido y verificado como Persona Natural."
                : "El RUC corresponde a un contribuyente de tipo '" + tipoContribuyente
                + "', no es Persona Natural.";

        return new ContribuyenteResponse(
                ruc,
                cedula,
                true,
                esPersonaNatural,
                SriApiClient.firstText(data, "razonSocial"),
                SriApiClient.firstText(data, "nombreComercial"),
                tipoContribuyente,
                SriApiClient.firstText(data, "estadoContribuyenteRuc", "estadoContribuyente"),
                SriApiClient.firstText(data, "actividadEconomicaPrincipal"),
                SriApiClient.firstText(data, "categoria"),
                mensaje,
                data
        );
    }

    public VehiculoMatriculaResponse consultarVehiculoYMatricula(String rawPlaca) {
        String placa = normalizePlaca(rawPlaca);

        boolean existe = sriApiClient.existePorNumeroPlaca(placa);
        if (!existe) {
            return new VehiculoMatriculaResponse(
                    placa, false, null, List.of(), BigDecimal.ZERO,
                    "La placa ingresada no existe en la base vehicular del SRI."
            );
        }

        Optional<VehiculoResponse> vehiculoOpt = sriApiClient.obtenerPorPlaca(placa);
        if (vehiculoOpt.isEmpty()) {
            return new VehiculoMatriculaResponse(
                    placa, true, null, List.of(), BigDecimal.ZERO,
                    "La placa existe, pero el SRI no devolvio detalles del vehiculo."
            );
        }

        VehiculoResponse vehiculo = vehiculoOpt.get();
        List<RubroMatriculaDto> rubros = List.of();
        BigDecimal totalPagar = BigDecimal.ZERO;

        if (vehiculo.codigoVehiculo() != null && !vehiculo.codigoVehiculo().isBlank()) {
            rubros = sriApiClient.obtenerRubrosPorCodigoVehiculo(vehiculo.codigoVehiculo());
            totalPagar = rubros.stream()
                    .map(RubroMatriculaDto::valorRubro)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        String mensaje = rubros.isEmpty()
                ? "Vehiculo encontrado. No registra valores pendientes de matricula en este momento."
                : "Vehiculo encontrado y rubros de matricula consultados correctamente.";

        return new VehiculoMatriculaResponse(placa, true, vehiculo, rubros, totalPagar, mensaje);
    }

    private String normalizeRuc(String rawRuc) {
        if (rawRuc == null) {
            throw new IllegalArgumentException("El numero de RUC es obligatorio.");
        }
        String clean = rawRuc.trim().replaceAll("\\s+", "");
        if (!clean.matches("\\d{13}")) {
            throw new IllegalArgumentException("El RUC debe contener exactamente 13 digitos numericos.");
        }
        return clean;
    }

    private String normalizePlaca(String rawPlaca) {
        if (rawPlaca == null) {
            throw new IllegalArgumentException("La placa del vehiculo es obligatoria.");
        }
        String clean = rawPlaca.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s-]+", "");
        if (!clean.matches("[A-Z]{2,3}\\d{3,4}")) {
            throw new IllegalArgumentException("Formato de placa invalido. Ejemplo valido: PCB3080.");
        }
        return clean;
    }
}
