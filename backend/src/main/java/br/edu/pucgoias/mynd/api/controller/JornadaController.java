package br.edu.pucgoias.mynd.api.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.JornadaResponse;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.service.JornadaService;

/** GET /jornada, só PACIENTE (contrato 3.25). */
@RestController
public class JornadaController {

    private final JornadaService service;

    public JornadaController(JornadaService service) {
        this.service = service;
    }

    @GetMapping("/jornada")
    public JornadaResponse jornada(@AuthenticationPrincipal Usuario paciente) {
        return service.jornada(paciente);
    }
}
