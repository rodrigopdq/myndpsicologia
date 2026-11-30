package br.edu.pucgoias.mynd.ui.psicologa.disponibilidade;

import android.content.Context;

import br.edu.pucgoias.mynd.R;

/** Liga o enum da API (SEGUNDA, TERCA...) ao nome que aparece na tela. */
public final class DiasDaSemana {

    /** Ordem do seletor: começa na segunda, como a agenda de uma clínica. */
    public static final String[] CODIGOS =
            {"SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"};

    private DiasDaSemana() {
    }

    public static String[] nomes(Context context) {
        return context.getResources().getStringArray(R.array.psi_dias_semana);
    }

    public static String nome(Context context, String codigo) {
        int posicao = posicao(codigo);
        return posicao < 0 ? codigo : nomes(context)[posicao];
    }

    public static int posicao(String codigo) {
        for (int i = 0; i < CODIGOS.length; i++) {
            if (CODIGOS[i].equals(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
