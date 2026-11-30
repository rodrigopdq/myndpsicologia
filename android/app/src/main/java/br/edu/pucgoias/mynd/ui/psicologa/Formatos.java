package br.edu.pucgoias.mynd.ui.psicologa;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatação de datas e nomes usada nas telas da psicóloga. */
public final class Formatos {

    public static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DIA_E_HORA =
            DateTimeFormatter.ofPattern("EEE, dd/MM 'às' HH:mm", PORTUGUES);

    private Formatos() {
    }

    public static String hora(OffsetDateTime dataHora) {
        return HORA.format(dataHora);
    }

    /** "27/11/2026". Aceita "2026-11-27"; devolve null se vier null. */
    public static String data(String isoData) {
        return isoData == null ? null : DATA_CURTA.format(LocalDate.parse(isoData));
    }

    /** "sex, 04/12 às 15:30" (sem o ponto que o Java põe na abreviação: "sex."). */
    public static String diaEHora(OffsetDateTime dataHora) {
        return DIA_E_HORA.format(dataHora).replace(".", "");
    }

    public static String primeiroNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "";
        }
        return nome.trim().split("\\s+")[0];
    }

    public static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        return texto.substring(0, 1).toUpperCase(PORTUGUES) + texto.substring(1);
    }
}
