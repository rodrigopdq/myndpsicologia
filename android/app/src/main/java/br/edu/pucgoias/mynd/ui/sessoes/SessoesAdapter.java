package br.edu.pucgoias.mynd.ui.sessoes;

import android.annotation.SuppressLint;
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

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.databinding.ItemSessaoBinding;
import br.edu.pucgoias.mynd.domain.Sessao;
import br.edu.pucgoias.mynd.domain.StatusSessao;

public class SessoesAdapter extends ListAdapter<Sessao, SessoesAdapter.SessaoViewHolder> {

    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final ZoneId FUSO_DO_NEGOCIO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    /** Quem usa o adapter decide o que acontece ao tocar em "Cancelar". */
    public interface AoCancelar {
        void cancelar(Sessao sessao);
    }

    private final AoCancelar aoCancelar;

    /** Sem conexão (lista do aparelho) não dá para cancelar: a ação precisa do servidor. */
    private boolean podeCancelar = true;

    public SessoesAdapter(AoCancelar aoCancelar) {
        super(COMPARADOR);
        this.aoCancelar = aoCancelar;
    }

    /** Conexão caiu ou voltou: todos os cards mudam (o Cancelar aparece ou some), então redesenha tudo. */
    @SuppressLint("NotifyDataSetChanged")
    public void setPodeCancelar(boolean podeCancelar) {
        if (this.podeCancelar != podeCancelar) {
            this.podeCancelar = podeCancelar;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public SessaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSessaoBinding binding = ItemSessaoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SessaoViewHolder(binding, aoCancelar);
    }

    @Override
    public void onBindViewHolder(@NonNull SessaoViewHolder holder, int position) {
        holder.preencher(getItem(position), podeCancelar);
    }

    // ===== ViewHolder: guarda as views de um card =====

    public static class SessaoViewHolder extends RecyclerView.ViewHolder {

        private final ItemSessaoBinding binding;
        private final AoCancelar aoCancelar;

        SessaoViewHolder(ItemSessaoBinding binding, AoCancelar aoCancelar) {
            super(binding.getRoot());
            this.binding = binding;
            this.aoCancelar = aoCancelar;
        }

        void preencher(Sessao sessao, boolean comConexao) {
            Context contexto = binding.getRoot().getContext();

            String mes = sessao.getInicio().getMonth().getDisplayName(TextStyle.SHORT, PORTUGUES);
            String diaSemana = sessao.getInicio().getDayOfWeek().getDisplayName(TextStyle.SHORT, PORTUGUES);

            binding.textMes.setText(mes.replace(".", "").toUpperCase(PORTUGUES));
            binding.textDia.setText(String.format(PORTUGUES, "%02d", sessao.getInicio().getDayOfMonth()));
            binding.textDiaSemana.setText(capitalizar(diaSemana.replace(".", "")));
            binding.textNomePsicologa.setText(sessao.getNomePsicologa());
            binding.textHorario.setText(contexto.getString(R.string.sessoes_horario_formato,
                    FORMATO_HORA.format(sessao.getInicio()),
                    FORMATO_HORA.format(sessao.getFim())));

            pintarStatus(contexto, sessao.getStatus());
            mostrarBotaoCancelar(contexto, sessao, comConexao);
        }

        /** RN02: só sessão AGENDADA que ainda não começou pode ser cancelada, e só com conexão. */
        private void mostrarBotaoCancelar(Context contexto, Sessao sessao, boolean comConexao) {
            boolean podeCancelar = comConexao
                    && sessao.getStatus() == StatusSessao.AGENDADA
                    && sessao.getInicio().isAfter(LocalDateTime.now(FUSO_DO_NEGOCIO));

            binding.botaoCancelar.setVisibility(podeCancelar ? View.VISIBLE : View.GONE);
            binding.botaoCancelar.setContentDescription(contexto.getString(R.string.sessoes_cancelar_cd,
                    FORMATO_DIA_MES.format(sessao.getInicio()), FORMATO_HORA.format(sessao.getInicio())));
            binding.botaoCancelar.setOnClickListener(v -> aoCancelar.cancelar(sessao));
        }

        private void pintarStatus(Context contexto, StatusSessao status) {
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

            binding.textStatus.setText(texto);
            binding.textStatus.setTextColor(ContextCompat.getColor(contexto, corTexto));
            binding.textStatus.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(contexto, corFundo)));
        }

        private static String capitalizar(String texto) {
            return texto.substring(0, 1).toUpperCase(PORTUGUES) + texto.substring(1);
        }
    }

    // ===== Comparador: diz ao ListAdapter o que mudou entre duas listas =====

    private static final DiffUtil.ItemCallback<Sessao> COMPARADOR = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Sessao antiga, @NonNull Sessao nova) {
            return antiga.getId() == nova.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Sessao antiga, @NonNull Sessao nova) {
            return antiga.getStatus().equals(nova.getStatus())
                    && antiga.getInicio().equals(nova.getInicio());
        }
    };
}