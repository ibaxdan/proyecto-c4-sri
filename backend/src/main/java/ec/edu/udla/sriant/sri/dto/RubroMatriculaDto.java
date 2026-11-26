package ec.edu.udla.sriant.sri.dto;

import java.math.BigDecimal;

public record RubroMatriculaDto(
        String codigoRubro,
        String descripcionRubro,
        String tipoComponente,
        String anioDesde,
        String anioHasta,
        BigDecimal valorRubro
) {
}
