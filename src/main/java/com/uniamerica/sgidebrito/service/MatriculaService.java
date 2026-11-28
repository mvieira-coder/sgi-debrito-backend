package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.dto.MatriculaDto;
import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class MatriculaService {
    private final MatriculaRepository matriculas;
    private final ClienteRepository clientes;
    private final TransacaoRepository caixa;

    public MatriculaService(
            MatriculaRepository matriculas, ClienteRepository clientes, TransacaoRepository caixa) {
        this.matriculas = matriculas;
        this.clientes = clientes;
        this.caixa = caixa;
    }

    public List<Matricula> listarTodas() {
        return matriculas.findAll();
    }

    // As três gravações usam a mesma transação. O bloqueio evita perder crédito em matrículas
    // simultâneas.
    @Transactional
    public Matricula salvar(MatriculaDto dados) {
        Cliente aluno =
                clientes.buscarParaMatricula(dados.clienteId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Aluno não encontrado"));
        if (!aluno.isAtivo())
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Aluno inativo não pode ser matriculado");
        if (aluno.getCategoria() != dados.categoria())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Categoria da matrícula deve ser a categoria do aluno");
        Matricula m = new Matricula();
        m.setCliente(aluno);
        m.setCategoria(dados.categoria());
        m.setPacote(dados.pacote().trim());
        m.setCargaHoraria(dados.cargaHoraria());
        m.setValor(dados.valor());
        m.setData(LocalDate.now());
        matriculas.saveAndFlush(m);
        aluno.setSaldoAulas(Math.addExact(aluno.getSaldoAulas(), dados.cargaHoraria()));
        clientes.saveAndFlush(aluno);
        Transacao receita = new Transacao();
        receita.setDescricao("Matrícula #" + m.getId() + " — " + m.getPacote());
        receita.setValor(m.getValor());
        receita.setTipo("ENTRADA");
        receita.setData(m.getData());
        receita.setPago(true);
        receita.setCliente(aluno);
        receita.setMatricula(m);
        caixa.saveAndFlush(receita);
        return m;
    }
}
