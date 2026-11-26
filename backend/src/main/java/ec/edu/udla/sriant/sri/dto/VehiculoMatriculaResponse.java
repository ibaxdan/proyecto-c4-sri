package ec.edu.udla.sriant.sri.dto;

import java.math.BigDecimal;
import java.util.List;

public record VehiculoMatriculaResponse(
        String placa,
        boolean existePlaca,
        VehiculoResponse vehiculo,
        List<RubroMatriculaDto> rubros,
        BigDecimal totalPagar,
        String mensaje
) {
}
