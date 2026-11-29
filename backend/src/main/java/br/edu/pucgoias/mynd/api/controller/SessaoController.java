package br.edu.pucgoias.mynd.api.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.CancelamentoResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoRequest;
import br.edu.pucgoias.mynd.api.dto.SessaoResponse;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.service.AgendaService;
import br.edu.pucgoias.mynd.api.service.SessaoService;
import jakarta.validation.Valid;

/** Agendamento e consulta de sessões (contrato 3.12 a 3.15). */
@RestController
@RequestMapping("/sessoes")
public class SessaoController {

    private final AgendaService agendaService;
    private final SessaoService sessaoService;

    public SessaoController(AgendaService agendaService, SessaoService sessaoService) {
        this.agendaService = agendaService;
        this.sessaoService = sessaoService;
    }

    /** Só PACIENTE agenda (regra no SegurancaConfig). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResponse agendar(@AuthenticationPrincipal Usuario paciente, @Valid @RequestBody SessaoRequest req) {
        return agendaService.agendar(paciente, req);
    }

    @GetMapping
    public List<SessaoResponse> listar(@AuthenticationPrincipal Usuario usuario,
                                       @RequestParam(required = false) StatusSessao status,
                                       @RequestParam(required = false) LocalDate de,
                                       @RequestParam(required = false) LocalDate ate,
                                       @RequestParam(required = false) String ordem,
                                       @RequestParam(required = false) Long pacienteId) {
        return sessaoService.listar(usuario, new SessaoService.Filtros(status, de, ate, ordem, pacienteId));
    }

    /** 200 com a sessão, ou 204 (sem corpo) quando não há próxima sessão. */
    @GetMapping("/proxima")
    public ResponseEntity<SessaoResponse> proxima(@AuthenticationPrincipal Usuario usuario) {
        return sessaoService.proxima(usuario)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    public SessaoResponse buscar(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id) {
        return sessaoService.buscar(usuario, id);
    }

    /** Só PACIENTE cancela (regra no SegurancaConfig). Sem corpo na requisição. */
    @PostMapping("/{id}/cancelar")
    public CancelamentoResponse cancelar(@AuthenticationPrincipal Usuario paciente, @PathVariable Long id) {
        return sessaoService.cancelar(paciente, id);
    }
}
