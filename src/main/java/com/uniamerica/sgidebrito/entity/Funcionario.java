package com.uniamerica.sgidebrito.entity;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Funcionario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(unique = true)
    private String cpf;

    private String telefone;
    private String email;
    private String cargo;
    private String categoriaCnh;

    @Column(unique = true)
    private String numeroCnh;

    private LocalDate validadeCnh;

    @Column(nullable = false)
    private boolean ativo = true;
}
