package br.edu.pucgoias.mynd.api.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.DiaHorariosResponse;
import br.edu.pucgoias.mynd.api.dto.PsicologaResponse;
import br.edu.pucgoias.mynd.api.service.AgendaService;
import br.edu.pucgoias.mynd.api.service.PsicologaService;

/** Rotas do paciente para escolher psicóloga e horário (contrato 3.10 e 3.11). */
@RestController
@RequestMapping("/psicologas")
public class PsicologaController {

    private final PsicologaService psicologaService;
    private final AgendaService agendaService;

    public PsicologaController(PsicologaService psicologaService, AgendaService agendaService) {
        this.psicologaService = psicologaService;
        this.agendaService = agendaService;
    }

    @GetMapping
    public List<PsicologaResponse> listar(@RequestParam(required = false) String busca,
                                          @RequestParam(required = false) String especialidade) {
        return psicologaService.listar(busca, especialidade);
    }

    /** Datas no formato 2026-12-04 (o Spring converte para LocalDate). */
    @GetMapping("/{id}/horarios-livres")
    public List<DiaHorariosResponse> horariosLivres(@PathVariable Long id,
                                                    @RequestParam LocalDate inicio,
                                                    @RequestParam LocalDate fim) {
        return agendaService.horariosLivres(id, inicio, fim);
    }
}
