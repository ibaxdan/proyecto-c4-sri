package ec.edu.udla.sriant.sri.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record VehiculoResponse(
        String codigoVehiculo,
        String numeroPlaca,
        String numeroCamvCpn,
        String marca,
        String modelo,
        String anioModelo,
        String cilindraje,
        String clase,
        String servicio,
        String color,
        String paisFabricacion,
        String ultimoAnioPagado,
        JsonNode rawData
) {
}
