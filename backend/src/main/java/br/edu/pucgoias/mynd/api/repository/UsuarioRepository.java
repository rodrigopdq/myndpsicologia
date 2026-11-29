package br.edu.pucgoias.mynd.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.pucgoias.mynd.api.entity.Usuario;

/**
 * Acesso à tabela usuarios. O Spring Data gera o SQL a partir do nome do método
 * (ex.: existsByEmail vira "select count(*) > 0 from usuarios where email = ?").
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);
}
