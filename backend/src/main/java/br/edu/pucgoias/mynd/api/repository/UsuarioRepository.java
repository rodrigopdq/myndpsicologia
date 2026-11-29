package br.edu.pucgoias.mynd.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;

/**
 * Acesso à tabela usuarios. O Spring Data gera o SQL a partir do nome do método
 * (ex.: existsByEmail vira "select count(*) > 0 from usuarios where email = ?").
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    List<Usuario> findByPerfil(Perfil perfil);

    /**
     * Busca a psicóloga travando a linha no banco (SELECT ... FOR UPDATE) até o fim da transação.
     * Assim, dois pacientes agendando ao mesmo tempo com ela são atendidos um de cada vez,
     * e o segundo vê a sessão do primeiro (evita reserva dupla).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarParaAtualizar(Long id);
}
