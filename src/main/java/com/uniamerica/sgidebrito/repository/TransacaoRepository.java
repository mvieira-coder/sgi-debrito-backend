package com.uniamerica.sgidebrito.repository;

import com.uniamerica.sgidebrito.entity.Transacao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {}
