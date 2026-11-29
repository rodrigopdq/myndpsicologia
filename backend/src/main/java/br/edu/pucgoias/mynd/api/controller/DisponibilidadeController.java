package br.edu.pucgoias.mynd.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.DisponibilidadeRequest;
import br.edu.pucgoias.mynd.api.dto.DisponibilidadeResponse;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.service.DisponibilidadeService;
import jakarta.validation.Valid;

/** CRUD das faixas de atendimento. Só PSICOLOGA (regra no SegurancaConfig). */
@RestController
@RequestMapping("/disponibilidades")
public class DisponibilidadeController {

    private final DisponibilidadeService service;

    public DisponibilidadeController(DisponibilidadeService service) {
        this.service = service;
    }

    @GetMapping
    public List<DisponibilidadeResponse> listar(@AuthenticationPrincipal Usuario psicologa) {
        return service.listar(psicologa);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisponibilidadeResponse criar(@AuthenticationPrincipal Usuario psicologa,
                                         @Valid @RequestBody DisponibilidadeRequest req) {
        return service.criar(psicologa, req);
    }

    @PutMapping("/{id}")
    public DisponibilidadeResponse atualizar(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id,
                                             @Valid @RequestBody DisponibilidadeRequest req) {
        return service.atualizar(psicologa, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Usuario psicologa, @PathVariable Long id) {
        service.excluir(psicologa, id);
    }
}
