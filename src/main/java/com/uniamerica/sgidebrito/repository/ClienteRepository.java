package com.uniamerica.sgidebrito.repository;

import com.uniamerica.sgidebrito.entity.Cliente;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByCpfAndIdNot(String cpf, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cliente c where c.id=:id")
    Optional<Cliente> buscarParaMatricula(Long id);
}
