package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.dto.VeiculoDto;
import com.uniamerica.sgidebrito.entity.Veiculo;
import com.uniamerica.sgidebrito.service.VeiculoService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {
    private final VeiculoService service;

    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Veiculo> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Veiculo buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Veiculo> salvar(@Valid @RequestBody VeiculoDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dados.toEntity()));
    }

    @PutMapping("/{id}")
    public Veiculo atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoDto dados) {
        return service.atualizar(id, dados.toEntity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
