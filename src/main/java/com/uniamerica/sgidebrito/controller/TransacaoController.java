package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.entity.Transacao;
import com.uniamerica.sgidebrito.service.TransacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/transacoes")
@CrossOrigin("*")
public class TransacaoController {

    @Autowired
    private TransacaoService transacaoService;

    @PostMapping
    public ResponseEntity<Transacao> salvar(@RequestBody Transacao transacao) {
        return ResponseEntity.ok(transacaoService.salvar(transacao));
    }

    @GetMapping
    public ResponseEntity<List<Transacao>> listarTodas() {
        return ResponseEntity.ok(transacaoService.listarTodas());
    }

    @GetMapping("/saldo")
    public ResponseEntity<BigDecimal> consultarSaldo() {
        return ResponseEntity.ok(transacaoService.calcularSaldo());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        transacaoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
