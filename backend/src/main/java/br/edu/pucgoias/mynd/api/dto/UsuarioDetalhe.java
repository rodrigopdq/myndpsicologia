package br.edu.pucgoias.mynd.api.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import br.edu.pucgoias.mynd.api.entity.Perfil;
import br.edu.pucgoias.mynd.api.entity.Usuario;
import br.edu.pucgoias.mynd.api.util.Datas;

/**
 * Resposta do GET /usuarios/me (contrato 3.4).
 * Campos nulos não aparecem no JSON: o paciente não recebe crp/bio
 * e a psicóloga não recebe cpf/telefone.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsuarioDetalhe(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        String cpf,
        String telefone,
        String crp,
        String especialidade,
        String abordagem,
        String bio,
        OffsetDateTime criadoEm) {

    public static UsuarioDetalhe de(Usuario u) {
        return new UsuarioDetalhe(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                u.getCpf(), u.getTelefone(), u.getCrp(), u.getEspecialidade(),
                u.getAbordagem(), u.getBio(), Datas.noFusoDoNegocio(u.getCriadoEm()));
    }
}
