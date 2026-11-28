package com.uniamerica.sgidebrito.dto;

import com.uniamerica.sgidebrito.entity.*;

import jakarta.validation.constraints.*;

public record UsuarioDto(
        @NotBlank @Size(max = 255) String nome,
        @NotBlank @Email @Size(max = 255) String login,
        @Size(max = 72) String senha,
        @NotNull Papel papel) {
    public Usuario toEntity() {
        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setLogin(login.trim().toLowerCase(java.util.Locale.ROOT));
        u.setSenha(senha);
        u.setPapel(papel);
        return u;
    }
}
