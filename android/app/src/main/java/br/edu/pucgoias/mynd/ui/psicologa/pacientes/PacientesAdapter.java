package br.edu.pucgoias.mynd.ui.psicologa.pacientes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.function.Consumer;

import br.edu.pucgoias.mynd.R;
import br.edu.pucgoias.mynd.data.remoto.dto.psicologa.PacienteResumoDto;
import br.edu.pucgoias.mynd.databinding.ItemPsiPacienteBinding;
import br.edu.pucgoias.mynd.ui.psicologa.Formatos;

public class PacientesAdapter extends ListAdapter<PacienteResumoDto, PacientesAdapter.PacienteViewHolder> {

    private final Consumer<PacienteResumoDto> aoTocar;

    public PacientesAdapter(Consumer<PacienteResumoDto> aoTocar) {
        super(COMPARADOR);
        this.aoTocar = aoTocar;
    }

    @NonNull
    @Override
    public PacienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PacienteViewHolder(ItemPsiPacienteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PacienteViewHolder holder, int position) {
        PacienteResumoDto paciente = getItem(position);
        ItemPsiPacienteBinding b = holder.binding;
        Context contexto = b.getRoot().getContext();

        b.textInicial.setText(paciente.nome.substring(0, 1).toUpperCase(Formatos.PORTUGUES));
        b.textNome.setText(paciente.nome);

        String resumo = contexto.getResources().getQuantityString(
                R.plurals.psi_pacientes_sessoes, paciente.totalSessoes, paciente.totalSessoes);
        if (paciente.ultimaSessao != null) {
            resumo += contexto.getString(R.string.psi_pacientes_ultima, Formatos.data(paciente.ultimaSessao));
        }
        b.textResumo.setText(resumo);

        if (paciente.proximaSessao != null) {
            b.textProxima.setVisibility(View.VISIBLE);
            b.textProxima.setText(contexto.getString(R.string.psi_pacientes_proxima,
                    Formatos.diaEHora(OffsetDateTime.parse(paciente.proximaSessao))));
        } else {
            b.textProxima.setVisibility(View.GONE);
        }
        b.getRoot().setOnClickListener(v -> aoTocar.accept(paciente));
    }

    static class PacienteViewHolder extends RecyclerView.ViewHolder {
        final ItemPsiPacienteBinding binding;

        PacienteViewHolder(ItemPsiPacienteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<PacienteResumoDto> COMPARADOR =
            new DiffUtil.ItemCallback<PacienteResumoDto>() {
                @Override
                public boolean areItemsTheSame(@NonNull PacienteResumoDto a, @NonNull PacienteResumoDto b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull PacienteResumoDto a, @NonNull PacienteResumoDto b) {
                    return a.totalSessoes == b.totalSessoes
                            && Objects.equals(a.ultimaSessao, b.ultimaSessao)
                            && Objects.equals(a.proximaSessao, b.proximaSessao);
                }
            };
}
