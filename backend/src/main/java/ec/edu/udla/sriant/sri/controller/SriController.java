package ec.edu.udla.sriant.sri.controller;

import ec.edu.udla.sriant.sri.dto.ContribuyenteResponse;
import ec.edu.udla.sriant.sri.dto.VehiculoMatriculaResponse;
import ec.edu.udla.sriant.sri.service.SriService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del microservicio SRI.
 */
@RestController
@RequestMapping("/api/sri")
public class SriController {

    private final SriService sriService;

    public SriController(SriService sriService) {
        this.sriService = sriService;
    }

    @GetMapping("/contribuyente/{ruc}")
    public ResponseEntity<ContribuyenteResponse> consultarContribuyente(@PathVariable String ruc) {
        return ResponseEntity.ok(sriService.consultarContribuyente(ruc));
    }

    @GetMapping("/vehiculo/{placa}")
    public ResponseEntity<VehiculoMatriculaResponse> consultarVehiculo(@PathVariable String placa) {
        return ResponseEntity.ok(sriService.consultarVehiculoYMatricula(placa));
    }
}
