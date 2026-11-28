package com.uniamerica.sgidebrito.repository;

import com.uniamerica.sgidebrito.entity.Veiculo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    boolean existsByPlacaAndIdNot(String placa, Long id);
}
