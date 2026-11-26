package ec.edu.udla.sriant.ant.dto;

public record AntLicenciaResponse(
        String cedula,
        Integer puntos,
        String nombre,
        String origen,
        boolean desdeCache,
        boolean disponible,
        String mensaje,
        String fechaConsulta
) {
}
