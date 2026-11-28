package com.uniamerica.sgidebrito.config;

import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.UsuarioRepository;
import com.uniamerica.sgidebrito.service.UsuarioService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ContasIniciais implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final UsuarioService service;
    private final PasswordEncoder encoder;
    private final String email, senha;
    private final boolean migrar;

    public ContasIniciais(
            UsuarioRepository usuarios,
            UsuarioService service,
            PasswordEncoder encoder,
            @Value("${app.admin-email}") String email,
            @Value("${app.admin-senha}") String senha,
            @Value("${app.migrar-senhas}") boolean migrar) {
        this.usuarios = usuarios;
        this.service = service;
        this.encoder = encoder;
        this.email = email;
        this.senha = senha;
        this.migrar = migrar;
    }

    @Override
    public void run(String... args) {
        if (migrar)
            for (Usuario u : usuarios.findAll())
                if (u.getSenha() != null && !u.getSenha().matches("^\\$2[aby]\\$.*")) {
                    u.setSenha(encoder.encode(u.getSenha()));
                    u.setVersaoToken(u.getVersaoToken() + 1);
                    usuarios.save(u);
                }
        if (!email.isBlank() && usuarios.findByLoginIgnoreCase(email).isEmpty()) {
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
                throw new IllegalArgumentException("ADMIN_EMAIL deve ser um e-mail válido");
            Usuario u = new Usuario();
            u.setNome("Administrador");
            u.setLogin(email.toLowerCase(java.util.Locale.ROOT));
            u.setSenha(senha);
            u.setPapel(Papel.ADMIN);
            service.salvar(u);
        }
    }
}
