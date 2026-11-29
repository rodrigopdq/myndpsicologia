package br.edu.pucgoias.mynd.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import br.edu.pucgoias.mynd.api.security.JwtFiltro;
import br.edu.pucgoias.mynd.api.security.RespostasDeSeguranca;

/**
 * Configuração do Spring Security: quais rotas são públicas, onde entra o filtro JWT
 * e como responder 401/403 no formato do contrato.
 */
@Configuration
public class SegurancaConfig {

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http, JwtFiltro jwtFiltro,
                                                 RespostasDeSeguranca respostas) throws Exception {
        http
                // API REST sem cookies: CSRF não se aplica.
                .csrf(csrf -> csrf.disable())
                // Cada requisição é independente (stateless): o token JWT substitui a sessão.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/cadastro", "/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Regras por perfil (contrato, coluna "Perfil" da seção 3).
                        .requestMatchers("/disponibilidades/**").hasRole("PSICOLOGA")
                        .requestMatchers(HttpMethod.GET, "/psicologas/**").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.POST, "/sessoes", "/sessoes/*/cancelar").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/jornada").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/sessoes/*/status").hasRole("PSICOLOGA")
                        .requestMatchers(HttpMethod.POST, "/sessoes/*/evolucao").hasRole("PSICOLOGA")
                        .requestMatchers("/pacientes/**", "/evolucoes/**").hasRole("PSICOLOGA")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respostas)
                        .accessDeniedHandler(respostas))
                // O filtro JWT roda antes do filtro padrão de login do Spring.
                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Hash de senha com BCrypt (inclui "sal" aleatório: a mesma senha gera hashes diferentes). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
