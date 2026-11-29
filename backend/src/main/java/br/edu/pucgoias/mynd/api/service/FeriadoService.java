package br.edu.pucgoias.mynd.api.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Consulta os feriados nacionais na BrasilAPI (serviço externo usado na RN01).
 * GET https://brasilapi.com.br/api/feriados/v1/{ano}
 *
 * Tratamento de falhas (R10): se a BrasilAPI estiver fora do ar ou demorar mais de 3 segundos,
 * registramos o problema no log e seguimos sem bloquear feriados (contrato 3.11).
 * Os resultados que deram certo ficam em memória (cache) para não consultar a cada requisição.
 */
@Service
public class FeriadoService {

    private static final Logger log = LoggerFactory.getLogger(FeriadoService.class);

    /** Formato de cada item devolvido pela BrasilAPI. */
    record FeriadoBrasilApi(LocalDate date, String name, String type) {
    }

    private final RestClient restClient;
    private final Map<Integer, Set<LocalDate>> cachePorAno = new ConcurrentHashMap<>();

    public FeriadoService(@Value("${mynd.brasilapi.url}") String urlBase) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(3));
        fabrica.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
    }

    public boolean ehFeriado(LocalDate data) {
        return feriadosDoAno(data.getYear()).contains(data);
    }

    public Set<LocalDate> feriadosDoAno(int ano) {
        Set<LocalDate> emCache = cachePorAno.get(ano);
        if (emCache != null) {
            return emCache;
        }
        try {
            List<FeriadoBrasilApi> resposta = restClient.get()
                    .uri("/api/feriados/v1/{ano}", ano)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<List<FeriadoBrasilApi>>() {
                    });
            Set<LocalDate> datas = resposta == null ? Set.of()
                    : resposta.stream().map(FeriadoBrasilApi::date).collect(Collectors.toUnmodifiableSet());
            cachePorAno.put(ano, datas); // só guarda em cache quando deu certo
            return datas;
        } catch (Exception e) {
            log.warn("BrasilAPI indisponível ao consultar feriados de {}: {}. Seguindo sem bloquear feriados.",
                    ano, e.getMessage());
            return Set.of();
        }
    }
}
