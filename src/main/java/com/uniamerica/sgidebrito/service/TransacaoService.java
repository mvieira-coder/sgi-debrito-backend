package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.Transacao;
import com.uniamerica.sgidebrito.repository.TransacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransacaoService {

    @Autowired
    private TransacaoRepository transacaoRepository;

    public Transacao salvar(Transacao transacao) {
        if (transacao.getData() == null) {
            transacao.setData(LocalDate.now());
        }
        if (transacao.getTipo() != null) {
            transacao.setTipo(transacao.getTipo().toUpperCase());
        }
        return transacaoRepository.save(transacao);
    }

    public List<Transacao> listarTodas() {
        return transacaoRepository.findAll();
    }

    public void deletar(Long id) {
        transacaoRepository.deleteById(id);
    }

    public BigDecimal calcularSaldo() {
        List<Transacao> todas = transacaoRepository.findAll();
        BigDecimal saldo = BigDecimal.ZERO;

        for (Transacao t : todas) {
            if (t.getValor() != null && t.getTipo() != null) {
                if ("ENTRADA".equalsIgnoreCase(t.getTipo())) {
                    saldo = saldo.add(t.getValor());
                } else if ("SAIDA".equalsIgnoreCase(t.getTipo())) {
                    saldo = saldo.subtract(t.getValor());
                }
            }
        }
        return saldo;
    }
}
