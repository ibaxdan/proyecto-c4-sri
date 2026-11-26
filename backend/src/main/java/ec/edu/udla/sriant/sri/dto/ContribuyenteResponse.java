package ec.edu.udla.sriant.sri.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record ContribuyenteResponse(
        String numeroRuc,
        String cedula,
        boolean existeContribuyente,
        boolean esPersonaNatural,
        String razonSocial,
        String nombreComercial,
        String tipoContribuyente,
        String estadoContribuyente,
        String actividadEconomicaPrincipal,
        String categoria,
        String mensaje,
        JsonNode rawData
) {
}
