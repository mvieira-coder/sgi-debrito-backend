package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.dto.TransacaoDto;
import com.uniamerica.sgidebrito.entity.Transacao;
import com.uniamerica.sgidebrito.service.TransacaoService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/transacoes")
public class TransacaoController {
    private final TransacaoService service;

    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Transacao> salvar(@Valid @RequestBody TransacaoDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dados));
    }

    @GetMapping
    public List<Transacao> listar() {
        return service.listarTodas();
    }

    @GetMapping("/saldo")
    public BigDecimal saldo() {
        return service.calcularSaldo();
    }

    @PutMapping("/{id}/pagamento")
    public Transacao pagar(@PathVariable Long id) {
        return service.registrarPagamento(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}
