package com.uniamerica.sgidebrito.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoDto(
        @NotBlank @Size(max = 255) String descricao,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal valor,
        @NotBlank @Pattern(regexp = "ENTRADA|SAIDA") String tipo,
        LocalDate data,
        LocalDate vencimento,
        @NotNull Boolean pago,
        @Positive Long clienteId,
        @Positive Long funcionarioId) {}
