package br.edu.pucgoias.mynd.ui.psicologa.disponibilidade;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.DisponibilidadeDto;
import br.edu.pucgoias.mynd.databinding.ItemPsiDisponibilidadeBinding;

/** Um card por faixa: dia, horário e os botões editar e excluir. */
public class DisponibilidadeAdapter extends ListAdapter<DisponibilidadeDto, DisponibilidadeAdapter.FaixaViewHolder> {

    public interface Acoes {
        void editar(DisponibilidadeDto faixa);

        void excluir(DisponibilidadeDto faixa);
    }

    private final Acoes acoes;

    public DisponibilidadeAdapter(Acoes acoes) {
        super(COMPARADOR);
        this.acoes = acoes;
    }

    @NonNull
    @Override
    public FaixaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FaixaViewHolder(ItemPsiDisponibilidadeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FaixaViewHolder holder, int position) {
        DisponibilidadeDto faixa = getItem(position);
        ItemPsiDisponibilidadeBinding b = holder.binding;
        b.textDia.setText(DiasDaSemana.nome(b.getRoot().getContext(), faixa.diaSemana));
        b.textHorario.setText(b.getRoot().getContext().getString(
                R.string.sessoes_horario_formato, faixa.horaInicio.toString(), faixa.horaFim.toString()));
        b.botaoEditar.setOnClickListener(v -> acoes.editar(faixa));
        b.botaoExcluir.setOnClickListener(v -> acoes.excluir(faixa));
    }

    static class FaixaViewHolder extends RecyclerView.ViewHolder {
        final ItemPsiDisponibilidadeBinding binding;

        FaixaViewHolder(ItemPsiDisponibilidadeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<DisponibilidadeDto> COMPARADOR =
            new DiffUtil.ItemCallback<DisponibilidadeDto>() {
                @Override
                public boolean areItemsTheSame(@NonNull DisponibilidadeDto a, @NonNull DisponibilidadeDto b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull DisponibilidadeDto a, @NonNull DisponibilidadeDto b) {
                    return a.diaSemana.equals(b.diaSemana) && a.horaInicio.equals(b.horaInicio)
                            && a.horaFim.equals(b.horaFim);
                }
            };
}
