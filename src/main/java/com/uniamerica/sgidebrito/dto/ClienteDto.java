package com.uniamerica.sgidebrito.dto;

import com.uniamerica.sgidebrito.entity.*;

import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
public class ClienteDto {
    @NotBlank
    @Size(max = 255)
    private String nome;

    @NotBlank
    @Pattern(regexp = "[0-9]{11}", message = "CPF deve conter 11 dígitos")
    private String cpf;

    @NotBlank
    @Size(max = 30)
    private String telefone;

    @Email
    @Size(max = 255)
    private String email;

    @NotNull @PastOrPresent private LocalDate nascimento;
    @NotNull private Categoria categoria;

    public Cliente toEntity() {
        Cliente c = new Cliente();
        c.setNome(nome.trim());
        c.setCpf(cpf);
        c.setTelefone(telefone);
        c.setEmail(email);
        c.setNascimento(nascimento);
        c.setCategoria(categoria);
        return c;
    }
}
