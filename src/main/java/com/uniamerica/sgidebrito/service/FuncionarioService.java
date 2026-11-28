package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.Funcionario;
import com.uniamerica.sgidebrito.repository.FuncionarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FuncionarioService {
    private final FuncionarioRepository repository;

    public FuncionarioService(FuncionarioRepository repository) {
        this.repository = repository;
    }

    public List<Funcionario> listarTodos() {
        return repository.findAll();
    }

    public Funcionario buscarPorId(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Funcionário não encontrado"));
    }

    public Funcionario salvar(Funcionario dados) {
        dados.setId(null);
        dados.setAtivo(true);
        conferirUnicidade(dados, 0L);
        return repository.save(dados);
    }

    @Transactional
    public Funcionario atualizar(Long id, Funcionario dados) {
        Funcionario f = buscarPorId(id);
        conferirUnicidade(dados, id);
        f.setNome(dados.getNome());
        f.setCpf(dados.getCpf());
        f.setTelefone(dados.getTelefone());
        f.setEmail(dados.getEmail());
        f.setCargo(dados.getCargo());
        f.setCategoriaCnh(dados.getCategoriaCnh());
        f.setNumeroCnh(dados.getNumeroCnh());
        f.setValidadeCnh(dados.getValidadeCnh());
        return repository.save(f);
    }

    public void excluir(Long id) {
        Funcionario f = buscarPorId(id);
        f.setAtivo(false);
        repository.save(f);
    }

    private void conferirUnicidade(Funcionario f, Long id) {
        if (f.getCargo() != null) f.setCargo(f.getCargo().trim());
        if (f.getNumeroCnh() != null && f.getNumeroCnh().isBlank()) f.setNumeroCnh(null);
        if ("Instrutor".equalsIgnoreCase(f.getCargo())
                && (f.getNumeroCnh() == null
                        || f.getCategoriaCnh() == null
                        || f.getValidadeCnh() == null))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Instrutor precisa de número, categoria e validade da CNH");
        if (repository.existsByCpfAndIdNot(f.getCpf(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
        if (f.getNumeroCnh() != null && repository.existsByNumeroCnhAndIdNot(f.getNumeroCnh(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CNH já cadastrada");
    }
}
