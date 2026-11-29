package br.edu.pucgoias.mynd.api.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.edu.pucgoias.mynd.api.entity.Sessao;
import br.edu.pucgoias.mynd.api.entity.StatusSessao;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {

    List<Sessao> findByPacienteId(Long pacienteId);

    List<Sessao> findByPsicologaId(Long psicologaId);

    /**
     * Sessões da psicóloga que ocupam a agenda e se sobrepõem ao intervalo [inicio, fim).
     * Dois intervalos se sobrepõem quando um começa antes do outro terminar, e vice-versa.
     */
    @Query("""
            select s from Sessao s
            where s.psicologa.id = :psicologaId
              and s.status not in (br.edu.pucgoias.mynd.api.entity.StatusSessao.CANCELADA,
                                   br.edu.pucgoias.mynd.api.entity.StatusSessao.CANCELAMENTO_TARDIO)
              and s.inicio < :fim and s.fim > :inicio
            """)
    List<Sessao> ocupadasDaPsicologa(Long psicologaId, Instant inicio, Instant fim);

    /** Mesma ideia, para não deixar o paciente marcar duas sessões no mesmo horário. */
    @Query("""
            select s from Sessao s
            where s.paciente.id = :pacienteId
              and s.status not in (br.edu.pucgoias.mynd.api.entity.StatusSessao.CANCELADA,
                                   br.edu.pucgoias.mynd.api.entity.StatusSessao.CANCELAMENTO_TARDIO)
              and s.inicio < :fim and s.fim > :inicio
            """)
    List<Sessao> ocupadasDoPaciente(Long pacienteId, Instant inicio, Instant fim);

    Optional<Sessao> findFirstByPacienteIdAndStatusAndFimAfterOrderByInicioAsc(
            Long pacienteId, StatusSessao status, Instant agora);

    Optional<Sessao> findFirstByPsicologaIdAndStatusAndFimAfterOrderByInicioAsc(
            Long psicologaId, StatusSessao status, Instant agora);
}
