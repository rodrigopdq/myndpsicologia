package br.edu.pucgoias.mynd.api.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Relógio usado pelos services para saber "agora".
 * Injetar o Clock (em vez de chamar Instant.now() direto) permite testar regras de horário
 * com uma data fixa.
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
