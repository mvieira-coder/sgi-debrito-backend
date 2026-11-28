package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.dto.MatriculaDto;
import com.uniamerica.sgidebrito.entity.Matricula;
import com.uniamerica.sgidebrito.service.MatriculaService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/matriculas")
public class MatriculaController {
    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Matricula> listar() {
        return service.listarTodas();
    }

    @PostMapping
    public ResponseEntity<Matricula> salvar(@Valid @RequestBody MatriculaDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dados));
    }
}
