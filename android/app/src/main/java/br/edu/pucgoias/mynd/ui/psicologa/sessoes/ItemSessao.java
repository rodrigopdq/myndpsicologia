package br.edu.pucgoias.mynd.ui.psicologa.sessoes;

import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.SessaoDto;

/** Uma sessão e, no prontuário, a evolução registrada para ela (pode ser null). */
public class ItemSessao {

    public final SessaoDto sessao;
    public final EvolucaoDto evolucao;

    public ItemSessao(SessaoDto sessao, EvolucaoDto evolucao) {
        this.sessao = sessao;
        this.evolucao = evolucao;
    }

    /** RN04: evolução só em sessão REALIZADA, uma por sessão. */
    public boolean podeRegistrarEvolucao() {
        return evolucao == null && SessaoDto.REALIZADA.equals(sessao.status);
    }
}
