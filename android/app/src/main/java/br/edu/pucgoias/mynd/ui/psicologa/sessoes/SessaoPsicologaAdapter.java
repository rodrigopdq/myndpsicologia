package br.edu.pucgoias.mynd.ui.psicologa.sessoes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.time.OffsetDateTime;
import java.time.format.TextStyle;
import java.util.Objects;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.domain.StatusSessao;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.EvolucaoDto;
import br.edu.pucgoias.mynd.data.remoto.dto.SessaoResponse;
import br.edu.pucgoias.mynd.databinding.ItemPsiSessaoBinding;
import br.edu.pucgoias.mynd.ui.psicologa.Formatos;

/**
 * Lista de sessões da psicóloga.
 * Na aba Sessões mostra o nome do paciente; no prontuário mostra a evolução de cada sessão.
 */
public class SessaoPsicologaAdapter extends ListAdapter<ItemSessao, SessaoPsicologaAdapter.SessaoViewHolder> {

    public interface Acoes {
        /** status = REALIZADA ou FALTA. */
        void marcar(SessaoResponse sessao, StatusSessao status);

        /** Toque no card (na aba Sessões abre o prontuário do paciente). */
        void abrir(SessaoResponse sessao);

        void registrarEvolucao(SessaoResponse sessao);

        void editarEvolucao(EvolucaoDto evolucao);

        void excluirEvolucao(EvolucaoDto evolucao);
    }

    private final Acoes acoes;
    private final boolean modoProntuario;

    /** modoProntuario = true: mostra evoluções e o botão "Registrar evolução". */
    public SessaoPsicologaAdapter(Acoes acoes, boolean modoProntuario) {
        super(COMPARADOR);
        this.acoes = acoes;
        this.modoProntuario = modoProntuario;
    }

    @NonNull
    @Override
    public SessaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SessaoViewHolder(ItemPsiSessaoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SessaoViewHolder holder, int position) {
        ItemSessao item = getItem(position);
        SessaoResponse sessao = item.sessao;
        ItemPsiSessaoBinding b = holder.binding;
        Context contexto = b.getRoot().getContext();
        OffsetDateTime inicio = sessao.inicio;

        String mes = inicio.getMonth().getDisplayName(TextStyle.SHORT, Formatos.PORTUGUES);
        String diaSemana = inicio.getDayOfWeek().getDisplayName(TextStyle.SHORT, Formatos.PORTUGUES);
        b.textMes.setText(mes.replace(".", "").toUpperCase(Formatos.PORTUGUES));
        b.textDia.setText(String.format(Formatos.PORTUGUES, "%02d", inicio.getDayOfMonth()));
        b.textDiaSemana.setText(Formatos.capitalizar(diaSemana.replace(".", "")));
        b.textTitulo.setText(modoProntuario
                ? contexto.getString(R.string.psi_sessao_do_dia, Formatos.data(inicio.toLocalDate()))
                : sessao.paciente.nome);
        b.textHorario.setText(contexto.getString(R.string.sessoes_horario_formato,
                Formatos.hora(inicio), Formatos.hora(sessao.fim)));
        pintarStatus(b, contexto, sessao.status);

        // Card clicável só na aba Sessões (leva ao prontuário).
        if (modoProntuario) {
            b.cartao.setOnClickListener(null);
            b.cartao.setClickable(false);
        } else {
            b.cartao.setOnClickListener(v -> acoes.abrir(sessao));
        }

        preencherEvolucao(b, contexto, item.evolucao);
        preencherAcoes(b, item);
    }

    private void preencherEvolucao(ItemPsiSessaoBinding b, Context contexto, EvolucaoDto evolucao) {
        if (!modoProntuario || evolucao == null) {
            b.painelEvolucao.setVisibility(View.GONE);
            return;
        }
        b.painelEvolucao.setVisibility(View.VISIBLE);
        b.textEvolucao.setText(evolucao.texto);
        b.textCompartilhada.setText(evolucao.compartilhada
                ? R.string.psi_evolucao_compartilhada : R.string.psi_evolucao_privada);
        b.textCompartilhada.setTextColor(ContextCompat.getColor(contexto,
                evolucao.compartilhada ? R.color.sage_700 : R.color.muted));
        b.botaoEditarEvolucao.setOnClickListener(v -> acoes.editarEvolucao(evolucao));
        // RN04: depois de 24 horas só é possível editar. A API decide (podeExcluir).
        b.botaoExcluirEvolucao.setVisibility(evolucao.podeExcluir ? View.VISIBLE : View.GONE);
        b.botaoExcluirEvolucao.setOnClickListener(v -> acoes.excluirEvolucao(evolucao));
    }

    private void preencherAcoes(ItemPsiSessaoBinding b, ItemSessao item) {
        boolean presenca = item.podeMarcarPresenca();
        boolean evolucao = modoProntuario && item.podeRegistrarEvolucao();

        b.painelAcoes.setVisibility(presenca || evolucao ? View.VISIBLE : View.GONE);
        b.botaoFalta.setVisibility(presenca ? View.VISIBLE : View.GONE);
        b.botaoRealizada.setVisibility(presenca ? View.VISIBLE : View.GONE);
        b.botaoRegistrarEvolucao.setVisibility(evolucao ? View.VISIBLE : View.GONE);

        b.botaoFalta.setOnClickListener(v -> acoes.marcar(item.sessao, StatusSessao.FALTA));
        b.botaoRealizada.setOnClickListener(v -> acoes.marcar(item.sessao, StatusSessao.REALIZADA));
        b.botaoRegistrarEvolucao.setOnClickListener(v -> acoes.registrarEvolucao(item.sessao));
    }

    /** Mesmas cores da tela de sessões do paciente. */
    private static void pintarStatus(ItemPsiSessaoBinding b, Context contexto, StatusSessao status) {
        int texto;
        int corFundo;
        int corTexto;
        switch (status) {
            case AGENDADA:
                texto = R.string.status_agendada;
                corFundo = R.color.sage_100;
                corTexto = R.color.sage_700;
                break;
            case REALIZADA:
                texto = R.string.status_realizada;
                corFundo = R.color.sage_50;
                corTexto = R.color.muted;
                break;
            case CANCELADA:
                texto = R.string.status_cancelada;
                corFundo = R.color.blush;
                corTexto = R.color.terracotta_dark;
                break;
            case CANCELAMENTO_TARDIO:
                texto = R.string.status_cancelamento_tardio;
                corFundo = R.color.blush;
                corTexto = R.color.terracotta_dark;
                break;
            default:
                texto = R.string.status_falta;
                corFundo = R.color.cream;
                corTexto = R.color.ink;
                break;
        }
        b.textStatus.setText(texto);
        b.textStatus.setTextColor(ContextCompat.getColor(contexto, corTexto));
        b.textStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(contexto, corFundo)));
    }

    static class SessaoViewHolder extends RecyclerView.ViewHolder {
        final ItemPsiSessaoBinding binding;

        SessaoViewHolder(ItemPsiSessaoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<ItemSessao> COMPARADOR = new DiffUtil.ItemCallback<ItemSessao>() {
        @Override
        public boolean areItemsTheSame(@NonNull ItemSessao a, @NonNull ItemSessao b) {
            return a.sessao.id == b.sessao.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ItemSessao a, @NonNull ItemSessao b) {
            boolean mesmaEvolucao = a.evolucao == null ? b.evolucao == null
                    : b.evolucao != null && a.evolucao.id == b.evolucao.id
                    && Objects.equals(a.evolucao.atualizadaEm, b.evolucao.atualizadaEm)
                    && a.evolucao.podeExcluir == b.evolucao.podeExcluir;
            return a.sessao.status == b.sessao.status && mesmaEvolucao;
        }
    };
}
