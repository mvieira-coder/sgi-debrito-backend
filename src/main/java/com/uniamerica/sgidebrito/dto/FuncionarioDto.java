package com.uniamerica.sgidebrito.dto;

import com.uniamerica.sgidebrito.entity.Funcionario;

import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
public class FuncionarioDto {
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

    @NotBlank
    @Size(max = 255)
    private String cargo;

    @Pattern(regexp = "A|B|AB|C|D|E", message = "Categoria CNH inválida")
    private String categoriaCnh;

    @Pattern(regexp = "[0-9]{11}|", message = "CNH deve conter 11 dígitos")
    private String numeroCnh;

    private LocalDate validadeCnh;

    public Funcionario toEntity() {
        Funcionario f = new Funcionario();
        f.setNome(nome.trim());
        f.setCpf(cpf);
        f.setTelefone(telefone);
        f.setEmail(email);
        f.setCargo(cargo);
        f.setCategoriaCnh(categoriaCnh);
        f.setNumeroCnh(numeroCnh);
        f.setValidadeCnh(validadeCnh);
        return f;
    }
}
