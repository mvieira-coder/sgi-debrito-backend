package com.uniamerica.sgidebrito.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(unique = true)
    private String login;

    @JsonIgnore private String senha;

    @Enumerated(EnumType.STRING)
    private Papel papel;

    @Column(nullable = false)
    private boolean ativo = true;

    @JsonIgnore
    @Column(nullable = false)
    private long versaoToken = 0;
}
