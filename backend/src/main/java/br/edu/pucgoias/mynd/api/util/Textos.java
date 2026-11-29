package br.edu.pucgoias.mynd.api.util;

import java.text.Normalizer;
import java.util.Locale;

/** Utilitário para buscas sem diferenciar maiúsculas e acentos. */
public final class Textos {

    private Textos() {
    }

    /** "Clínica" vira "clinica". */
    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).trim();
    }

    public static boolean contem(String texto, String busca) {
        return normalizar(texto).contains(normalizar(busca));
    }
}
