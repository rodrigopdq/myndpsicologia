package br.edu.pucgoias.mynd.api.dto;

import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;

/** Objeto "Usuario (resumo)" do contrato 2.1. */
public record UsuarioResumo(Long id, String nome, String email, Perfil perfil) {

    public static UsuarioResumo de(Usuario u) {
        return new UsuarioResumo(u.getId(), u.getNome(), u.getEmail(), u.getPerfil());
    }
}
