package br.edu.pucgoias.mynd.api.service;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.pucgoias.mynd.api.dto.DisponibilidadeRequest;
import br.edu.pucgoias.mynd.api.dto.DisponibilidadeResponse;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;
import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.exception.ApiException;
import br.edu.pucgoias.mynd.api.repository.DisponibilidadeRepository;

/** Faixas de atendimento da psicóloga (US05, contrato 3.6 a 3.9). */
@Service
public class DisponibilidadeService {

    /** Ordem do contrato: dia da semana (domingo a sábado) e depois hora de início. */
    private static final Comparator<Disponibilidade> ORDEM = Comparator
            .comparing(Disponibilidade::getDiaSemana)
            .thenComparing(Disponibilidade::getHoraInicio);

    private final DisponibilidadeRepository repository;

    public DisponibilidadeService(DisponibilidadeRepository repository) {
        this.repository = repository;
    }

    public List<DisponibilidadeResponse> listar(Usuario psicologa) {
        return repository.findByPsicologaId(psicologa.getId()).stream()
                .sorted(ORDEM)
                .map(DisponibilidadeResponse::de)
                .toList();
    }

    @Transactional
    public DisponibilidadeResponse criar(Usuario psicologa, DisponibilidadeRequest req) {
        validar(psicologa, req, null);
        Disponibilidade nova = new Disponibilidade(psicologa, req.diaSemana(), req.horaInicio(), req.horaFim());
        return DisponibilidadeResponse.de(repository.save(nova));
    }

    @Transactional
    public DisponibilidadeResponse atualizar(Usuario psicologa, Long id, DisponibilidadeRequest req) {
        Disponibilidade existente = buscarDaPsicologa(psicologa, id);
        validar(psicologa, req, id);
        existente.setDiaSemana(req.diaSemana());
        existente.setHoraInicio(req.horaInicio());
        existente.setHoraFim(req.horaFim());
        return DisponibilidadeResponse.de(existente); // a transação salva a alteração no fim
    }

    /** Sessões já agendadas nessa faixa NÃO são canceladas (contrato 3.9). */
    @Transactional
    public void excluir(Usuario psicologa, Long id) {
        repository.delete(buscarDaPsicologa(psicologa, id));
    }

    private Disponibilidade buscarDaPsicologa(Usuario psicologa, Long id) {
        Disponibilidade d = repository.findById(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Disponibilidade não encontrada."));
        if (!d.getPsicologa().getId().equals(psicologa.getId())) {
            throw ApiException.acessoNegado(); // faixa de outra psicóloga
        }
        return d;
    }

    /**
     * Regras do contrato 3.7: início antes do fim, faixa de pelo menos 50 minutos
     * e sem sobreposição com outra faixa da mesma psicóloga no mesmo dia.
     * @param idIgnorado no PUT, a própria faixa não conta como sobreposição.
     */
    private void validar(Usuario psicologa, DisponibilidadeRequest req, Long idIgnorado) {
        if (!req.horaInicio().isBefore(req.horaFim())) {
            throw ApiException.validacao("horaFim", "A hora de fim deve ser depois da hora de início.");
        }
        if (Duration.between(req.horaInicio(), req.horaFim()).compareTo(Sessao.DURACAO) < 0) {
            throw ApiException.validacao("horaFim", "A faixa deve ter pelo menos 50 minutos.");
        }
        boolean sobrepoe = repository.findByPsicologaIdAndDiaSemana(psicologa.getId(), req.diaSemana()).stream()
                .filter(outra -> !outra.getId().equals(idIgnorado))
                .anyMatch(outra -> req.horaInicio().isBefore(outra.getHoraFim())
                        && outra.getHoraInicio().isBefore(req.horaFim()));
        if (sobrepoe) {
            throw new ApiException(HttpStatus.CONFLICT, "DISPONIBILIDADE_SOBREPOSTA",
                    "Esta faixa se sobrepõe a outra já cadastrada nesse dia.");
        }
    }
}
