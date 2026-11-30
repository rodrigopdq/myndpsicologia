package br.edu.pucgoias.mynd.ui.psicologa;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.edu.pucgoias.mynd.databinding.IncludePsiEstadosBinding;

/** Desenha carregando, vazio, erro ou a lista, conforme o Estado (R10). Usado por todas as listas. */
public final class TelaDeLista {

    private TelaDeLista() {
    }

    public static <T> void mostrar(IncludePsiEstadosBinding estados, RecyclerView lista,
                                   Estado<? extends List<T>> estado, String textoVazio) {
        boolean carregando = estado.tipo == Estado.Tipo.CARREGANDO;
        boolean erro = estado.tipo == Estado.Tipo.ERRO;
        boolean vazio = estado.tipo == Estado.Tipo.SUCESSO
                && (estado.dados == null || estado.dados.isEmpty());

        estados.progresso.setVisibility(carregando ? View.VISIBLE : View.GONE);
        estados.painelErro.setVisibility(erro ? View.VISIBLE : View.GONE);
        estados.textErro.setText(erro ? estado.mensagem : null);
        estados.textVazio.setVisibility(vazio ? View.VISIBLE : View.GONE);
        estados.textVazio.setText(textoVazio);
        lista.setVisibility(carregando || erro ? View.GONE : View.VISIBLE);
    }
}
