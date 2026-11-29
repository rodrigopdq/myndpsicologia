package br.edu.pucgoias.mynd.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração do Spring Security.
 * Nesta etapa só o /health é público; as demais rotas exigem autenticação
 * (o login com JWT entra na etapa feature/api-auth).
 */
@Configuration
public class SegurancaConfig {

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // API REST sem cookies: CSRF não se aplica.
                .csrf(csrf -> csrf.disable())
                // Cada requisição é independente (stateless): nada de sessão no servidor.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/health").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
