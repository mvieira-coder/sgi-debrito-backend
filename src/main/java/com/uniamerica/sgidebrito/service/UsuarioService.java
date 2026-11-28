package com.uniamerica.sgidebrito.service;

import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    public Usuario salvar(Usuario dados) {
        dados.setId(null);
        conferirLogin(dados, 0L);
        conferirSenha(dados.getSenha());
        dados.setSenha(encoder.encode(dados.getSenha()));
        dados.setAtivo(true);
        dados.setVersaoToken(0);
        return repository.save(dados);
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dados) {
        Usuario u = buscarPorId(id);
        conferirLogin(dados, id);
        if (u.isAtivo() && u.getPapel() == Papel.ADMIN && dados.getPapel() != Papel.ADMIN)
            protegerUltimoAdmin();
        u.setNome(dados.getNome());
        u.setLogin(dados.getLogin());
        u.setPapel(dados.getPapel());
        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            conferirSenha(dados.getSenha());
            u.setSenha(encoder.encode(dados.getSenha()));
        }
        u.setVersaoToken(u.getVersaoToken() + 1);
        return repository.save(u);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario u = buscarPorId(id);
        if (u.isAtivo() && u.getPapel() == Papel.ADMIN) protegerUltimoAdmin();
        u.setAtivo(false);
        u.setVersaoToken(u.getVersaoToken() + 1);
        repository.save(u);
    }

    @Transactional
    public void encerrarSessoes(Long id) {
        Usuario u = buscarPorId(id);
        u.setVersaoToken(u.getVersaoToken() + 1);
        repository.save(u);
    }

    private void protegerUltimoAdmin() {
        if (repository.countByPapelAndAtivoTrue(Papel.ADMIN) <= 1)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Mantenha pelo menos um administrador ativo");
    }

    private void conferirLogin(Usuario u, Long id) {
        if (repository.existsByLoginIgnoreCaseAndIdNot(u.getLogin(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
    }

    private void conferirSenha(String senha) {
        if (senha == null
                || senha.length() < 8
                || senha.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Senha deve ter pelo menos 8 caracteres e no máximo 72 bytes");
    }
}
