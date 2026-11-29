package br.edu.pucgoias.mynd.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.pucgoias.mynd.api.entity.Evolucao;

public interface EvolucaoRepository extends JpaRepository<Evolucao, Long> {

    boolean existsBySessaoId(Long sessaoId);

    /** Prontuário: evoluções da psicóloga sobre um paciente, da sessão mais recente para a mais antiga. */
    List<Evolucao> findBySessaoPsicologaIdAndSessaoPacienteIdOrderBySessaoInicioDesc(Long psicologaId,
                                                                                   Long pacienteId);

    /** Jornada: só as evoluções compartilhadas com o paciente (RN04). */
    List<Evolucao> findBySessaoPacienteIdAndCompartilhadaTrueOrderBySessaoInicioDesc(Long pacienteId);
}
