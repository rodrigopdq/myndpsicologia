package br.edu.pucgoias.mynd.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Desliga o usuário/senha padrão do Spring Security: usamos login próprio com JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MyndApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyndApiApplication.class, args);
    }
}
