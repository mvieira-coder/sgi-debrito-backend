package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.dto.TransacaoDto;
import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.TransacaoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransacaoService {
    private final TransacaoRepository repository;
    private final ClienteService clientes;
    private final FuncionarioService funcionarios;

    public TransacaoService(
            TransacaoRepository repository,
            ClienteService clientes,
            FuncionarioService funcionarios) {
        this.repository = repository;
        this.clientes = clientes;
        this.funcionarios = funcionarios;
    }

    @Transactional
    public Transacao salvar(TransacaoDto dados) {
        Transacao t = new Transacao();
        t.setDescricao(dados.descricao().trim());
        t.setValor(dados.valor());
        t.setTipo(dados.tipo());
        t.setData(dados.data() == null ? LocalDate.now() : dados.data());
        t.setVencimento(dados.vencimento());
        t.setPago(dados.pago());
        if (dados.clienteId() != null) t.setCliente(clientes.buscarPorId(dados.clienteId()));
        if (dados.funcionarioId() != null)
            t.setFuncionario(funcionarios.buscarPorId(dados.funcionarioId()));
        return repository.save(t);
    }

    public List<Transacao> listarTodas() {
        return repository.findAll();
    }

    @Transactional
    public Transacao registrarPagamento(Long id) {
        Transacao t = buscar(id);
        t.setPago(true);
        return repository.save(t);
    }

    @Transactional
    public void deletar(Long id) {
        Transacao t = buscar(id);
        if (t.getMatricula() != null)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Receita de matrícula não pode ser excluída isoladamente");
        repository.delete(t);
    }

    public BigDecimal calcularSaldo() {
        BigDecimal saldo = BigDecimal.ZERO;
        for (Transacao t : repository.findAll())
            if (t.isPago())
                saldo =
                        "ENTRADA".equals(t.getTipo())
                                ? saldo.add(t.getValor())
                                : saldo.subtract(t.getValor());
        return saldo;
    }

    private Transacao buscar(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Movimentação não encontrada"));
    }
}
