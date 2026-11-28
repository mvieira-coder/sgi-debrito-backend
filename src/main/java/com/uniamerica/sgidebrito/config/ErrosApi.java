package com.uniamerica.sgidebrito.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ErrosApi {
    public record Erro(String mensagem) {}

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Erro> negocio(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new Erro(e.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Erro> validar(MethodArgumentNotValidException e) {
        String mensagem =
                e.getBindingResult().getFieldErrors().stream()
                        .map(f -> f.getField() + ": " + f.getDefaultMessage())
                        .findFirst()
                        .orElse("Dados inválidos");
        return ResponseEntity.badRequest().body(new Erro(mensagem));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Erro> json(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(new Erro("Dados inválidos ou campos não permitidos"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Erro> integridade(DataIntegrityViolationException e) {
        return ResponseEntity.status(409)
                .body(new Erro("Registro duplicado ou vínculo inválido; confira os dados"));
    }
}
