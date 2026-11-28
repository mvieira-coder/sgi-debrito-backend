package com.uniamerica.sgidebrito.dto;

import com.uniamerica.sgidebrito.entity.Categoria;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MatriculaDto(
        @NotNull @Positive Long clienteId,
        @NotNull Categoria categoria,
        @NotBlank @Size(max = 255) String pacote,
        @Min(1) @Max(1000) int cargaHoraria,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal valor) {}
