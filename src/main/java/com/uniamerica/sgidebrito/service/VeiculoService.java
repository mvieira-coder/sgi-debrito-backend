package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.Veiculo;
import com.uniamerica.sgidebrito.repository.VeiculoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VeiculoService {
    private final VeiculoRepository repository;

    public VeiculoService(VeiculoRepository repository) {
        this.repository = repository;
    }

    public List<Veiculo> listarTodos() {
        return repository.findAll();
    }

    public Veiculo buscarPorId(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Veículo não encontrado"));
    }

    public Veiculo salvar(Veiculo v) {
        v.setId(null);
        v.setAtivo(true);
        conferirPlaca(v, 0L);
        return repository.save(v);
    }

    @Transactional
    public Veiculo atualizar(Long id, Veiculo dados) {
        Veiculo v = buscarPorId(id);
        conferirPlaca(dados, id);
        v.setPlaca(dados.getPlaca());
        v.setModelo(dados.getModelo());
        v.setAno(dados.getAno());
        v.setCategoria(dados.getCategoria());
        v.setDisponivel(dados.isDisponivel());
        return repository.save(v);
    }

    public void excluir(Long id) {
        Veiculo v = buscarPorId(id);
        v.setAtivo(false);
        v.setDisponivel(false);
        repository.save(v);
    }

    private void conferirPlaca(Veiculo v, Long id) {
        if (repository.existsByPlacaAndIdNot(v.getPlaca(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Placa já cadastrada");
    }
}
