package br.edu.pucgoias.mynd.ui.psicologa.sessoes;

import java.time.OffsetDateTime;

import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.domain.StatusSessao;

/** Uma sessão e, no prontuário, a evolução registrada para ela (pode ser null). */
public class ItemSessao {

    public final SessaoResponse sessao;
    public final EvolucaoDto evolucao;

    public ItemSessao(SessaoResponse sessao, EvolucaoDto evolucao) {
        this.sessao = sessao;
        this.evolucao = evolucao;
    }

    /** Só dá para marcar REALIZADA ou FALTA numa sessão agendada que já começou (contrato 3.19). */
    public boolean podeMarcarPresenca() {
        return sessao.status == StatusSessao.AGENDADA && !sessao.inicio.isAfter(OffsetDateTime.now());
    }

    /** RN04: evolução só em sessão REALIZADA, uma por sessão. */
    public boolean podeRegistrarEvolucao() {
        return evolucao == null && sessao.status == StatusSessao.REALIZADA;
    }
}
