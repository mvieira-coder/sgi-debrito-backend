package com.uniamerica.sgidebrito.auth;

import com.uniamerica.sgidebrito.config.JwtServiceGenerator;
import com.uniamerica.sgidebrito.entity.Usuario;
import com.uniamerica.sgidebrito.repository.UsuarioRepository;
import com.uniamerica.sgidebrito.service.UsuarioService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class LoginController {
    public record Login(
            @NotBlank @Email String username, @NotBlank @Size(max = 72) String password) {}

    public record Sessao(String token, Usuario usuario) {}

    private final UsuarioRepository usuarios;
    private final UsuarioService service;
    private final PasswordEncoder encoder;
    private final JwtServiceGenerator jwt;

    public LoginController(
            UsuarioRepository usuarios,
            UsuarioService service,
            PasswordEncoder encoder,
            JwtServiceGenerator jwt) {
        this.usuarios = usuarios;
        this.service = service;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public Sessao logar(@Valid @RequestBody Login login) {
        Usuario u =
                usuarios.findByLoginIgnoreCase(login.username().trim())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "E-mail ou senha incorretos"));
        if (!u.isAtivo() || !encoder.matches(login.password(), u.getSenha()))
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos");
        return new Sessao(jwt.generateToken(u), u);
    }

    @GetMapping("/sessao")
    public Usuario sessao(@AuthenticationPrincipal Usuario u) {
        return u;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(@AuthenticationPrincipal Usuario u) {
        service.encerrarSessoes(u.getId());
    }
}
