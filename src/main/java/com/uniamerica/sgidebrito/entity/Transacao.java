package com.uniamerica.sgidebrito.entity;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Transacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private LocalDate data;

    private LocalDate vencimento;

    @Column(nullable = false)
    private boolean pago = true;

    @ManyToOne private Cliente cliente;
    @ManyToOne private Funcionario funcionario;

    @OneToOne
    @JoinColumn(unique = true)
    private Matricula matricula;
}
