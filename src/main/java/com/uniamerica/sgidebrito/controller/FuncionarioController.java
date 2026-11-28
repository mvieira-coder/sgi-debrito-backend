package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.dto.FuncionarioDto;
import com.uniamerica.sgidebrito.entity.Funcionario;
import com.uniamerica.sgidebrito.service.FuncionarioService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioService service;

    @Autowired
    public FuncionarioController(FuncionarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Funcionario>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Funcionario> salvar(@Valid @RequestBody FuncionarioDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dados.toEntity()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Funcionario> atualizar(
            @PathVariable Long id, @Valid @RequestBody FuncionarioDto dados) {
        return ResponseEntity.ok(service.atualizar(id, dados.toEntity()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
