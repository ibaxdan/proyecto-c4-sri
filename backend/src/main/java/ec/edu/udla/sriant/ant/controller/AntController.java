package ec.edu.udla.sriant.ant.controller;

import ec.edu.udla.sriant.ant.dto.AntLicenciaResponse;
import ec.edu.udla.sriant.ant.service.AntService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del microservicio ANT (consulta de puntos de licencia con cache fallback).
 */
@RestController
@RequestMapping("/api/ant")
public class AntController {

    private final AntService antService;

    public AntController(AntService antService) {
        this.antService = antService;
    }

    @GetMapping("/licencia/{cedula}")
    public ResponseEntity<AntLicenciaResponse> consultarLicencia(@PathVariable String cedula) {
        return ResponseEntity.ok(antService.consultarPuntosLicencia(cedula));
    }
}
