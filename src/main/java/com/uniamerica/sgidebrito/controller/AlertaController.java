package com.uniamerica.sgidebrito.controller;

import com.uniamerica.sgidebrito.service.AlertaService;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/alertas")
public class AlertaController {
    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlertaService.Alerta> listar() {
        return service.listar(LocalDate.now());
    }
}
