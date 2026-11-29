package br.edu.pucgoias.mynd.api.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.pucgoias.mynd.api.dto.UsuarioDetalhe;
import br.edu.pucgoias.mynd.api.entity.Usuario;

/** Dados do usuário logado (contrato 3.4). */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    /** @AuthenticationPrincipal entrega o usuário que o JwtFiltro carregou a partir do token. */
    @GetMapping("/me")
    public UsuarioDetalhe me(@AuthenticationPrincipal Usuario usuarioLogado) {
        return UsuarioDetalhe.de(usuarioLogado);
    }
}
