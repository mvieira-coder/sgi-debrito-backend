package com.uniamerica.sgidebrito.dto;

import com.uniamerica.sgidebrito.entity.*;

import jakarta.validation.constraints.*;

public record VeiculoDto(
        @NotBlank
                @Pattern(
                        regexp = "[A-Z]{3}[0-9][A-Z0-9][0-9]{2}",
                        message = "Placa inválida; use maiúsculas e sem hífen")
                String placa,
        @NotBlank @Size(max = 255) String modelo,
        @NotNull @Min(1900) @Max(2100) Integer ano,
        @NotNull Categoria categoria,
        boolean disponivel) {
    public Veiculo toEntity() {
        Veiculo v = new Veiculo();
        v.setPlaca(placa);
        v.setModelo(modelo.trim());
        v.setAno(ano);
        v.setCategoria(categoria);
        v.setDisponivel(disponivel);
        return v;
    }
}
