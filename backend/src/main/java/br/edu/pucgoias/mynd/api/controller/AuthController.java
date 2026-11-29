package br.edu.pucgoias.mynd.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.CadastroRequest;
import br.edu.pucgoias.mynd.api.dto.LoginRequest;
import br.edu.pucgoias.mynd.api.dto.TokenResponse;
import br.edu.pucgoias.mynd.api.service.AuthService;
import jakarta.validation.Valid;

/** Rotas públicas de cadastro e login (contrato 3.2 e 3.3). */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** @Valid dispara as validações do CadastroRequest; se falhar, vira 400 VALIDACAO. */
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse cadastrar(@Valid @RequestBody CadastroRequest req) {
        return authService.cadastrar(req);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}
