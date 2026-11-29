package br.edu.pucgoias.mynd.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.pucgoias.mynd.api.entity.DiaSemana;
import br.edu.pucgoias.mynd.api.entity.Disponibilidade;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Long> {

    List<Disponibilidade> findByPsicologaId(Long psicologaId);

    List<Disponibilidade> findByPsicologaIdAndDiaSemana(Long psicologaId, DiaSemana diaSemana);

    boolean existsByPsicologaId(Long psicologaId);
}
