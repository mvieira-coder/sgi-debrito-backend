package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.*;

import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;

@Service
public class AlertaService {
    public record Alerta(String tipo, String descricao, LocalDate data) {}

    private final ClienteRepository clientes;
    private final FuncionarioRepository funcionarios;
    private final TransacaoRepository caixa;

    public AlertaService(
            ClienteRepository clientes,
            FuncionarioRepository funcionarios,
            TransacaoRepository caixa) {
        this.clientes = clientes;
        this.funcionarios = funcionarios;
        this.caixa = caixa;
    }

    public List<Alerta> listar(LocalDate hoje) {
        List<Alerta> alertas = new ArrayList<>();
        for (Cliente c : clientes.findAll())
            if (c.isAtivo()
                    && c.getNascimento() != null
                    && MonthDay.from(c.getNascimento()).equals(MonthDay.from(hoje)))
                alertas.add(new Alerta("ANIVERSARIO", "Aniversário de " + c.getNome(), hoje));
        for (Funcionario f : funcionarios.findAll())
            if (f.isAtivo()
                    && f.getValidadeCnh() != null
                    && !f.getValidadeCnh().isAfter(hoje.plusDays(30)))
                alertas.add(
                        new Alerta(
                                "CNH",
                                "CNH de " + f.getNome() + " vencida ou a vencer em até 30 dias",
                                f.getValidadeCnh()));
        for (Transacao t : caixa.findAll())
            if (!t.isPago()
                    && t.getVencimento() != null
                    && !t.getVencimento().isAfter(hoje.plusDays(30)))
                alertas.add(new Alerta("VENCIMENTO", t.getDescricao(), t.getVencimento()));
        alertas.sort(Comparator.comparing(Alerta::data));
        return alertas;
    }
}
