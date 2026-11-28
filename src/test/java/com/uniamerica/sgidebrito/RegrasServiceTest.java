package com.uniamerica.sgidebrito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.uniamerica.sgidebrito.dto.TransacaoDto;
import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.*;
import com.uniamerica.sgidebrito.service.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

class RegrasServiceTest {
    @Test
    void instrutorRejeitaCpfECnhDuplicados() {
        var repo = mock(FuncionarioRepository.class);
        var service = new FuncionarioService(repo);
        var f = new Funcionario();
        f.setCpf("12345678901");
        f.setNumeroCnh("11111111111");
        when(repo.existsByCpfAndIdNot(f.getCpf(), 0L)).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> service.salvar(f));
        when(repo.existsByCpfAndIdNot(f.getCpf(), 0L)).thenReturn(false);
        when(repo.existsByNumeroCnhAndIdNot(f.getNumeroCnh(), 0L)).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> service.salvar(f));
        verify(repo, never()).save(any());
    }

    @Test
    void caixaPreservaDataInformadaEConfereVinculos() {
        var repo = mock(TransacaoRepository.class);
        var clientes = mock(ClienteService.class);
        var funcionarios = mock(FuncionarioService.class);
        var service = new TransacaoService(repo, clientes, funcionarios);
        Cliente c = new Cliente();
        Funcionario f = new Funcionario();
        when(clientes.buscarPorId(1L)).thenReturn(c);
        when(funcionarios.buscarPorId(2L)).thenReturn(f);
        when(repo.save(any())).thenAnswer(a -> a.getArgument(0));
        var data = LocalDate.of(2026, 1, 5);
        var t =
                service.salvar(
                        new TransacaoDto(
                                "Despesa",
                                new BigDecimal("10.00"),
                                "SAIDA",
                                data,
                                null,
                                true,
                                1L,
                                2L));
        assertEquals(data, t.getData());
        assertSame(c, t.getCliente());
        assertSame(f, t.getFuncionario());
        assertNull(t.getId());
    }

    @Test
    void alertasIgnoramDatasDistantesAusentesERegistrosInativos() {
        var clientes = mock(ClienteRepository.class);
        var funcionarios = mock(FuncionarioRepository.class);
        var caixa = mock(TransacaoRepository.class);
        var hoje = LocalDate.of(2026, 11, 27);
        Cliente ativo = new Cliente();
        ativo.setNascimento(hoje.minusYears(20));
        ativo.setNome("Aniversariante");
        Cliente inativo = new Cliente();
        inativo.setAtivo(false);
        inativo.setNascimento(hoje.minusYears(20));
        Cliente outraData = new Cliente();
        outraData.setNascimento(hoje.minusYears(20).minusDays(1));
        when(clientes.findAll()).thenReturn(List.of(ativo, inativo, outraData, new Cliente()));
        Funcionario vencendo = new Funcionario();
        vencendo.setValidadeCnh(hoje.plusDays(30));
        Funcionario futuro = new Funcionario();
        futuro.setValidadeCnh(hoje.plusDays(31));
        Funcionario desligado = new Funcionario();
        desligado.setAtivo(false);
        desligado.setValidadeCnh(hoje);
        when(funcionarios.findAll())
                .thenReturn(List.of(vencendo, futuro, desligado, new Funcionario()));
        Transacao pendente = new Transacao();
        pendente.setPago(false);
        pendente.setVencimento(hoje.minusDays(1));
        Transacao pago = new Transacao();
        pago.setVencimento(hoje);
        Transacao longe = new Transacao();
        longe.setPago(false);
        longe.setVencimento(hoje.plusDays(31));
        Transacao semData = new Transacao();
        semData.setPago(false);
        when(caixa.findAll()).thenReturn(List.of(pendente, pago, longe, semData));
        var alertas = new AlertaService(clientes, funcionarios, caixa).listar(hoje);
        assertEquals(3, alertas.size());
        assertEquals(hoje.minusDays(1), alertas.get(0).data());
    }

    @Test
    void senhaObrigatoriaELimiteDeBytesSaoAplicados() {
        var repo = mock(UsuarioRepository.class);
        var service = new UsuarioService(repo, new BCryptPasswordEncoder());
        for (String senha : Arrays.asList(null, "curta", "á".repeat(40))) {
            Usuario u = new Usuario();
            u.setSenha(senha);
            assertThrows(ResponseStatusException.class, () -> service.salvar(u));
        }
        verify(repo, never()).save(any());
    }

    @Test
    void permiteRebaixarAdminSeOutroAdminPermaneceEPreservaSenhaNula() {
        var repo = mock(UsuarioRepository.class);
        var service = new UsuarioService(repo, new BCryptPasswordEncoder());
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setPapel(Papel.ADMIN);
        existente.setSenha("hash preservado");
        Usuario dados = new Usuario();
        dados.setLogin("novo@example.invalid");
        dados.setPapel(Papel.ATENDENTE);
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.countByPapelAndAtivoTrue(Papel.ADMIN)).thenReturn(2L);
        when(repo.save(any())).thenAnswer(a -> a.getArgument(0));
        service.atualizar(1L, dados);
        assertEquals(Papel.ATENDENTE, existente.getPapel());
        assertEquals("hash preservado", existente.getSenha());
    }

    @Test
    void permiteAtualizarAdminSemRebaixamentoEInativarQuandoHaOutro() {
        var repo = mock(UsuarioRepository.class);
        var service = new UsuarioService(repo, new BCryptPasswordEncoder());
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setPapel(Papel.ADMIN);
        Usuario dados = new Usuario();
        dados.setPapel(Papel.ADMIN);
        dados.setSenha("");
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any())).thenAnswer(a -> a.getArgument(0));
        when(repo.countByPapelAndAtivoTrue(Papel.ADMIN)).thenReturn(2L);
        service.atualizar(1L, dados);
        service.excluir(1L);
        assertFalse(existente.isAtivo());
        service.excluir(1L);
        service.atualizar(1L, dados);
    }
}
