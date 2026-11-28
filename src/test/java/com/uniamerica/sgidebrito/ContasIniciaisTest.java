package com.uniamerica.sgidebrito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.uniamerica.sgidebrito.config.ContasIniciais;
import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.UsuarioRepository;
import com.uniamerica.sgidebrito.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.*;

class ContasIniciaisTest {
    UsuarioRepository repository = mock(UsuarioRepository.class);
    UsuarioService service = mock(UsuarioService.class);
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void naoAlteraContasSemConfiguracaoExplicita() {
        new ContasIniciais(repository, service, encoder, "", "", false).run();
        verifyNoInteractions(repository, service);
    }

    @Test
    void migracaoConverteTextoUmaVezEPreservaHashesExistentes() {
        Usuario texto = new Usuario();
        texto.setSenha("senha antiga");
        Usuario hash = new Usuario();
        String bcrypt = encoder.encode("senha antiga");
        hash.setSenha(bcrypt);
        Usuario nulo = new Usuario();
        when(repository.findAll()).thenReturn(List.of(texto, hash, nulo));
        new ContasIniciais(repository, service, encoder, "", "", true).run();
        assertTrue(encoder.matches("senha antiga", texto.getSenha()));
        assertEquals(bcrypt, hash.getSenha());
        assertEquals(1, texto.getVersaoToken());
        verify(repository).save(texto);
        verify(repository, never()).save(hash);
        verify(repository, never()).save(nulo);
    }

    @Test
    void administradorInicialUsaCredencialExternaSemSobrescreverConta() {
        when(repository.findByLoginIgnoreCase("Admin@example.invalid"))
                .thenReturn(Optional.empty());
        new ContasIniciais(
                        repository,
                        service,
                        encoder,
                        "Admin@example.invalid",
                        "senha externa",
                        false)
                .run();
        var captor = ArgumentCaptor.forClass(Usuario.class);
        verify(service).salvar(captor.capture());
        assertEquals("admin@example.invalid", captor.getValue().getLogin());
        assertEquals(Papel.ADMIN, captor.getValue().getPapel());
    }

    @Test
    void naoRedefineSenhaDeAdministradorExistente() {
        when(repository.findByLoginIgnoreCase("admin@example.invalid"))
                .thenReturn(Optional.of(new Usuario()));
        new ContasIniciais(
                        repository, service, encoder, "admin@example.invalid", "outra senha", false)
                .run();
        verifyNoInteractions(service);
    }

    @Test
    void rejeitaEmailInicialInvalido() {
        when(repository.findByLoginIgnoreCase("invalido")).thenReturn(Optional.empty());
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new ContasIniciais(
                                        repository,
                                        service,
                                        encoder,
                                        "invalido",
                                        "senha externa",
                                        false)
                                .run());
        verifyNoInteractions(service);
    }
}
