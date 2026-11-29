package br.edu.pucgoias.mynd.api.dto;

import br.edu.pucgoias.mynd.api.entity.Usuario;

/** Objeto "Psicologa" do contrato (2.2). */
public record PsicologaResponse(Long id, String nome, String crp, String especialidade,
                                String abordagem, String bio) {

    public static PsicologaResponse de(Usuario u) {
        return new PsicologaResponse(u.getId(), u.getNome(), u.getCrp(), u.getEspecialidade(),
                u.getAbordagem(), u.getBio());
    }
}
