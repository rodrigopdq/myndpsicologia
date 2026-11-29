package br.edu.pucgoias.mynd.api.util;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/** Conversões de data para o fuso do negócio (contrato 1.3). */
public final class Datas {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private Datas() {
    }

    /** Ex.: 2026-12-05T12:00:00Z vira 2026-12-05T09:00:00-03:00. */
    public static OffsetDateTime noFusoDoNegocio(Instant instante) {
        if (instante == null) {
            return null;
        }
        return instante.truncatedTo(ChronoUnit.SECONDS).atZone(FUSO).toOffsetDateTime();
    }
}
