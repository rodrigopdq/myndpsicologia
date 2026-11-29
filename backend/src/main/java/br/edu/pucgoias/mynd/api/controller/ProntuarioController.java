package br.edu.pucgoias.mynd.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.EvolucaoRequest;
import br.edu.pucgoias.mynd.api.dto.EvolucaoResponse;
import br.edu.pucgoias.mynd.api.dto.PacienteResumoResponse;
import br.edu.pucgoias.mynd.api.dto.SessaoResponse;
import br.edu.pucgoias.mynd.api.dto.StatusSessaoRequest;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.service.ProntuarioService;
import jakarta.validation.Valid;

/** Rotas do prontuário, todas só para PSICOLOGA (contrato 3.19 a 3.24; regra no SegurancaConfig). */
@RestController
public class ProntuarioController {

    private final ProntuarioService service;

    public ProntuarioController(ProntuarioService service) {
        this.service = service;
    }

    @PatchMapping("/sessoes/{id}/status")
    public SessaoResponse alterarStatus(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id,
                                        @Valid @RequestBody StatusSessaoRequest req) {
        return service.alterarStatus(psicologa, id, req.status());
    }

    @GetMapping("/pacientes")
    public List<PacienteResumoResponse> pacientes(@AuthenticationPrincipal Usuario psicologa,
                                                  @RequestParam(required = false) String busca) {
        return service.listarPacientes(psicologa, busca);
    }

    @GetMapping("/pacientes/{id}/evolucoes")
    public List<EvolucaoResponse> evolucoes(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id) {
        return service.listarEvolucoes(psicologa, id);
    }

    @PostMapping("/sessoes/{id}/evolucao")
    @ResponseStatus(HttpStatus.CREATED)
    public EvolucaoResponse registrar(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id,
                                      @Valid @RequestBody EvolucaoRequest req) {
        return service.registrar(psicologa, id, req);
    }

    @PutMapping("/evolucoes/{id}")
    public EvolucaoResponse atualizar(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id,
                                      @Valid @RequestBody EvolucaoRequest req) {
        return service.atualizar(psicologa, id, req);
    }

    @DeleteMapping("/evolucoes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id) {
        service.excluir(psicologa, id);
    }
}
