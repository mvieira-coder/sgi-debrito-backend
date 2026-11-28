package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.Cliente;
import com.uniamerica.sgidebrito.repository.ClienteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Aluno não encontrado"));
    }

    public Cliente salvar(Cliente dados) {
        dados.setId(null);
        dados.setSaldoAulas(0);
        dados.setAtivo(true);
        conferirCpf(dados, 0L);
        return repository.save(dados);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dados) {
        Cliente c = buscarParaAlterar(id);
        conferirCpf(dados, id);
        c.setNome(dados.getNome());
        c.setCpf(dados.getCpf());
        c.setTelefone(dados.getTelefone());
        c.setEmail(dados.getEmail());
        c.setNascimento(dados.getNascimento());
        c.setCategoria(dados.getCategoria());
        return repository.save(c);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente c = buscarParaAlterar(id);
        c.setAtivo(false);
        repository.save(c);
    }

    private void conferirCpf(Cliente c, Long id) {
        if (repository.existsByCpfAndIdNot(c.getCpf(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
    }

    private Cliente buscarParaAlterar(Long id) {
        return repository
                .buscarParaMatricula(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Aluno não encontrado"));
    }
}
