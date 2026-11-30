package br.edu.pucgoias.mynd.data.remoto;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.function.Function;

/**
 * Ensina o Gson a converter um tipo que viaja como texto no JSON.
 * Ex.: "2026-12-04T15:30:00-03:00" ↔ OffsetDateTime, "2026-12-04" ↔ LocalDate, "08:00" ↔ LocalTime.
 * Escrita usa toString(), que nesses tipos já gera o formato ISO do contrato.
 */
public class AdaptadorDeTexto<T> extends TypeAdapter<T> {

    private final Function<String, T> leitor;

    /** @param leitor como transformar o texto no tipo (ex.: OffsetDateTime::parse). */
    public AdaptadorDeTexto(Function<String, T> leitor) {
        this.leitor = leitor;
    }

    @Override
    public void write(JsonWriter saida, T valor) throws IOException {
        if (valor == null) {
            saida.nullValue();
        } else {
            saida.value(valor.toString());
        }
    }

    @Override
    public T read(JsonReader entrada) throws IOException {
        if (entrada.peek() == JsonToken.NULL) {
            entrada.nextNull();
            return null;
        }
        return leitor.apply(entrada.nextString());
    }
}