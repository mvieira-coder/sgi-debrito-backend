package com.uniamerica.sgidebrito.repository;

import com.uniamerica.sgidebrito.entity.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLoginIgnoreCase(String login);

    boolean existsByLoginIgnoreCaseAndIdNot(String login, Long id);

    long countByPapelAndAtivoTrue(com.uniamerica.sgidebrito.entity.Papel papel);
}
