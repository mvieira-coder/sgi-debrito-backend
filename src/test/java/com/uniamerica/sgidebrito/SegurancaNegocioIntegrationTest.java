package com.uniamerica.sgidebrito;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.uniamerica.sgidebrito.config.JwtServiceGenerator;
import com.uniamerica.sgidebrito.dto.MatriculaDto;
import com.uniamerica.sgidebrito.entity.*;
import com.uniamerica.sgidebrito.repository.*;
import com.uniamerica.sgidebrito.service.MatriculaService;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

class SegurancaNegocioIntegrationTest {
    static ConfigurableApplicationContext context;
    static MockMvc mvc;
    static JdbcTemplate jdbc;
    UsuarioRepository usuarios;
    JwtServiceGenerator jwt;
    PasswordEncoder encoder;
    Usuario admin, atendente;
    String tokenAdmin, tokenAtendente;
    static final String SECRET = "c2dpLXRlc3RlLXNvbWVudGUtZW0tdGVzdGVzLTMya2V5ISE=";

    @BeforeAll
    static void iniciar() {
        context =
                new SpringApplicationBuilder(SgidebritoApplication.class)
                        .profiles("test")
                        .run("--server.port=0");
        mvc =
                MockMvcBuilders.webAppContextSetup((WebApplicationContext) context)
                        .apply(springSecurity())
                        .build();
        jdbc = context.getBean(JdbcTemplate.class);
    }

    @AfterAll
    static void encerrar() {
        if (context != null) context.close();
    }

    @BeforeEach
    void preparar() {
        for (String tabela :
                List.of("transacao", "matricula", "veiculo", "funcionario", "cliente", "usuario"))
            jdbc.update("delete from " + tabela);
        usuarios = context.getBean(UsuarioRepository.class);
        jwt = context.getBean(JwtServiceGenerator.class);
        encoder = context.getBean(PasswordEncoder.class);
        admin = conta("admin@example.invalid", Papel.ADMIN);
        atendente = conta("atendente@example.invalid", Papel.ATENDENTE);
        tokenAdmin = jwt.generateToken(admin);
        tokenAtendente = jwt.generateToken(atendente);
    }

    Usuario conta(String login, Papel papel) {
        Usuario u = new Usuario();
        u.setNome("Conta de teste");
        u.setLogin(login);
        u.setSenha(encoder.encode("senha1234"));
        u.setPapel(papel);
        return usuarios.save(u);
    }

    String aluno(String cpf) {
        return "{\"nome\":\"Aluno teste\",\"cpf\":\""
                + cpf
                + "\",\"telefone\":\"4500000000\",\"email\":\"aluno@example.invalid\",\"nascimento\":\"2000-01-01\",\"categoria\":\"B\"}";
    }

    long criarAluno() throws Exception {
        mvc.perform(
                        post("/clientes")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(aluno("12345678901")))
                .andExpect(status().isCreated());
        return jdbc.queryForObject("select id from cliente", Long.class);
    }

    String matricula(long aluno) {
        return "{\"clienteId\":"
                + aluno
                + ",\"categoria\":\"B\",\"pacote\":\"Pacote"
                + " inicial\",\"cargaHoraria\":10,\"valor\":250.50}";
    }

    void postarMatricula(long id, int status) throws Exception {
        mvc.perform(
                        post("/matriculas")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(matricula(id)))
                .andExpect(status().is(status));
    }

    String caixa(String tipo, String valor, boolean pago) {
        return "{\"descricao\":\"Movimento teste\",\"valor\":"
                + valor
                + ",\"tipo\":\""
                + tipo
                + "\",\"pago\":"
                + pago
                + "}";
    }

    @Test
    void loginValidoNaoRetornaSenha() throws Exception {
        mvc.perform(
                        post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"username\":\"ADMIN@example.invalid\",\"password\":\"senha1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.papel").value("ADMIN"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist())
                .andExpect(jsonPath("$.usuario.versaoToken").doesNotExist());
    }

    @Test
    void loginInvalidoInativoEUsuarioInexistente() throws Exception {
        for (String login : List.of("admin@example.invalid", "naoexiste@example.invalid"))
            mvc.perform(
                            post("/api/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(
                                            "{\"username\":\""
                                                    + login
                                                    + "\",\"password\":\"errada\"}"))
                    .andExpect(status().isUnauthorized());
        atendente.setAtivo(false);
        usuarios.save(atendente);
        mvc.perform(
                        post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"username\":\"atendente@example.invalid\",\"password\":\"senha1234\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(
                        post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"username\":\"invalido\",\"password\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/clientes",
                "/funcionarios",
                "/usuarios",
                "/veiculos",
                "/transacoes",
                "/matriculas",
                "/alertas",
                "/api/sessao"
            })
    void endpointsRejeitamAcessoSemToken(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/clientes",
                "/funcionarios",
                "/veiculos",
                "/transacoes",
                "/transacoes/saldo",
                "/matriculas",
                "/alertas",
                "/api/sessao"
            })
    void atendenteAcessaModulosOperacionais(String url) throws Exception {
        mvc.perform(get(url).header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk());
    }

    @Test
    void atendenteNaoAdministraContasNemSePromove() throws Exception {
        mvc.perform(get("/usuarios").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/usuarios")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"nome\":\"Intruso\",\"login\":\"intruso@example.invalid\",\"senha\":\"senha1234\",\"papel\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        assertEquals(2, usuarios.count());
    }

    @Test
    void tokenInvalidoExpiradoAssinaturaErradaEUsuarioRemovido() throws Exception {
        List<String> tokens =
                List.of(
                        "lixo",
                        new JwtServiceGenerator(SECRET, -1).generateToken(admin),
                        new JwtServiceGenerator(
                                        "b3V0cmEtY2hhdmUtZGUtdGVzdGUtMzItYnl0ZXMtb25seSE=", 60)
                                .generateToken(admin));
        for (String token : tokens)
            mvc.perform(get("/clientes").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        usuarios.delete(admin);
        mvc.perform(get("/clientes").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/clientes").header("Authorization", "Basic x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevogaTokenEInativacaoBloqueiaSessao() throws Exception {
        mvc.perform(post("/api/logout").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/sessao").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isUnauthorized());
        tokenAtendente = jwt.generateToken(usuarios.findById(atendente.getId()).orElseThrow());
        mvc.perform(
                        delete("/usuarios/" + atendente.getId())
                                .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/clientes").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void editarSemTrocarSenhaPreservaBCryptENaoExpoeHash() throws Exception {
        String hash = atendente.getSenha();
        String body =
                "{\"nome\":\"Nome"
                    + " novo\",\"login\":\"atendente@example.invalid\",\"senha\":\"\",\"papel\":\"ATENDENTE\"}";
        mvc.perform(
                        put("/usuarios/" + atendente.getId())
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.senha").doesNotExist());
        assertEquals(hash, usuarios.findById(atendente.getId()).orElseThrow().getSenha());
        mvc.perform(get("/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(jsonPath("$[0].senha").doesNotExist());
        mvc.perform(
                        put("/usuarios/" + atendente.getId())
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        body.replace(
                                                "\"senha\":\"\"", "\"senha\":\"novasenha123\"")))
                .andExpect(status().isOk());
        assertTrue(
                encoder.matches(
                        "novasenha123",
                        usuarios.findById(atendente.getId()).orElseThrow().getSenha()));
        mvc.perform(get("/clientes").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void criarContaExigeSenhaValidaEEmailUnico() throws Exception {
        String body =
                "{\"nome\":\"Nova"
                    + " conta\",\"login\":\"nova@example.invalid\",\"senha\":\"senha1234\",\"papel\":\"ATENDENTE\"}";
        mvc.perform(
                        post("/usuarios")
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body.replace("senha1234", "curta")))
                .andExpect(status().isBadRequest());
        mvc.perform(
                        post("/usuarios")
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.senha").doesNotExist());
        mvc.perform(
                        post("/usuarios")
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void naoRemoveNemRebaixaUltimoAdministrador() throws Exception {
        mvc.perform(
                        delete("/usuarios/" + admin.getId())
                                .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isConflict());
        mvc.perform(
                        put("/usuarios/" + admin.getId())
                                .header("Authorization", "Bearer " + tokenAdmin)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"nome\":\"Admin\",\"login\":\"admin@example.invalid\",\"papel\":\"ATENDENTE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cpfDuplicadoEntradaInvalidaEInativacaoPreservamAluno() throws Exception {
        long id = criarAluno();
        mvc.perform(
                        post("/clientes")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(aluno("12345678901")))
                .andExpect(status().isConflict());
        mvc.perform(
                        post("/clientes")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(aluno("x")))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/clientes/" + id).header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNoContent());
        assertFalse(context.getBean(ClienteRepository.class).findById(id).orElseThrow().isAtivo());
        postarMatricula(id, 409);
    }

    @Test
    void matriculaCreditaAulasEReceitaVinculadaNaMesmaTransacao() throws Exception {
        long id = criarAluno();
        postarMatricula(id, 201);
        assertEquals(
                10,
                jdbc.queryForObject(
                        "select saldo_aulas from cliente where id=?", Integer.class, id));
        assertEquals(1, jdbc.queryForObject("select count(*) from matricula", Integer.class));
        assertEquals(
                1,
                jdbc.queryForObject(
                        "select count(*) from transacao where matricula_id is not null",
                        Integer.class));
        mvc.perform(get("/transacoes/saldo").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(content().string("250.50"));
        long transacao = jdbc.queryForObject("select id from transacao", Long.class);
        mvc.perform(
                        delete("/transacoes/" + transacao)
                                .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isConflict());
    }

    @Test
    void matriculaRejeitaCategoriaErradaAlunoAusenteEValoresInvalidos() throws Exception {
        long id = criarAluno();
        mvc.perform(
                        post("/matriculas")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(matricula(id).replace("\"B\"", "\"A\"")))
                .andExpect(status().isBadRequest());
        postarMatricula(999999, 404);
        mvc.perform(
                        post("/matriculas")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(matricula(id).replace("250.50", "-1")))
                .andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("select count(*) from matricula", Integer.class));
    }

    @Test
    void falhaNoCaixaReverteMatriculaESaldo() throws Exception {
        long id = criarAluno();
        jdbc.execute("alter table transacao add constraint teste_rollback check (valor < 0)");
        try {
            postarMatricula(id, 409);
            assertEquals(0, jdbc.queryForObject("select count(*) from matricula", Integer.class));
            assertEquals(
                    0,
                    jdbc.queryForObject(
                            "select saldo_aulas from cliente where id=?", Integer.class, id));
            assertEquals(0, jdbc.queryForObject("select count(*) from transacao", Integer.class));
        } finally {
            removerConstraint("transacao", "teste_rollback");
        }
    }

    @Test
    void falhaNoCreditoReverteMatricula() throws Exception {
        long id = criarAluno();
        jdbc.execute("alter table cliente add constraint teste_credito check (saldo_aulas < 5)");
        try {
            postarMatricula(id, 409);
            assertEquals(0, jdbc.queryForObject("select count(*) from matricula", Integer.class));
            assertEquals(
                    0,
                    jdbc.queryForObject(
                            "select saldo_aulas from cliente where id=?", Integer.class, id));
        } finally {
            removerConstraint("cliente", "teste_credito");
        }
    }

    void removerConstraint(String tabela, String nome) throws Exception {
        boolean mysql;
        try (var c = jdbc.getDataSource().getConnection()) {
            mysql = c.getMetaData().getDatabaseProductName().equalsIgnoreCase("MySQL");
        }
        jdbc.execute(
                "alter table " + tabela + (mysql ? " drop check " : " drop constraint ") + nome);
    }

    @Test
    void matriculasConcorrentesNaoPerdemCredito() throws Exception {
        long id = criarAluno();
        var executor = Executors.newFixedThreadPool(2);
        try {
            var service = context.getBean(MatriculaService.class);
            var a =
                    executor.submit(
                            () ->
                                    service.salvar(
                                            new MatriculaDto(
                                                    id,
                                                    Categoria.B,
                                                    "Pacote A",
                                                    5,
                                                    new BigDecimal("50.00"))));
            var b =
                    executor.submit(
                            () ->
                                    service.salvar(
                                            new MatriculaDto(
                                                    id,
                                                    Categoria.B,
                                                    "Pacote B",
                                                    7,
                                                    new BigDecimal("70.00"))));
            a.get(30, TimeUnit.SECONDS);
            b.get(30, TimeUnit.SECONDS);
            assertEquals(
                    12,
                    jdbc.queryForObject(
                            "select saldo_aulas from cliente where id=?", Integer.class, id));
            assertEquals(2, jdbc.queryForObject("select count(*) from transacao", Integer.class));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void caixaValidaTipoValorIdESaldoRealizado() throws Exception {
        for (String body :
                List.of(
                        caixa("SAIDA", "-10", true),
                        caixa("OUTRO", "10", true),
                        caixa("ENTRADA", "10", true).replace("{", "{\"id\":42,")))
            mvc.perform(
                            post("/transacoes")
                                    .header("Authorization", "Bearer " + tokenAtendente)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                    .andExpect(status().isBadRequest());
        for (String body :
                List.of(
                        caixa("ENTRADA", "100.00", true),
                        caixa("SAIDA", "30.00", true),
                        caixa("ENTRADA", "20.00", false)))
            mvc.perform(
                            post("/transacoes")
                                    .header("Authorization", "Bearer " + tokenAtendente)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                    .andExpect(status().isCreated());
        mvc.perform(get("/transacoes/saldo").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(content().string("70.00"));
        long pendente =
                jdbc.queryForObject("select id from transacao where pago=false", Long.class);
        mvc.perform(
                        put("/transacoes/" + pendente + "/pagamento")
                                .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk());
        mvc.perform(get("/transacoes/saldo").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(content().string("90.00"));
        mvc.perform(
                        delete("/transacoes/" + pendente)
                                .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNoContent());
        mvc.perform(
                        delete("/transacoes/999999")
                                .header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNotFound());
    }

    @Test
    void veiculosTemCrudUnicidadeEInativacao() throws Exception {
        String body =
                "{\"placa\":\"ABC1D23\",\"modelo\":\"Carro"
                        + " escola\",\"ano\":2024,\"categoria\":\"B\",\"disponivel\":true}";
        mvc.perform(
                        post("/veiculos")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isCreated());
        long id = jdbc.queryForObject("select id from veiculo", Long.class);
        mvc.perform(
                        post("/veiculos")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isConflict());
        mvc.perform(get("/veiculos/" + id).header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/veiculos/" + id)
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body.replace("2024", "2025")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ano").value(2025));
        mvc.perform(delete("/veiculos/" + id).header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNoContent());
        mvc.perform(get("/veiculos/" + id).header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.disponivel").value(false));
        mvc.perform(get("/veiculos/999999").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isNotFound());
    }

    @Test
    void alertasUsamDatasReaisEOmitemAusencias() throws Exception {
        long id = criarAluno();
        LocalDate hoje = LocalDate.now();
        jdbc.update(
                "update cliente set nascimento=? where id=?",
                java.sql.Date.valueOf(hoje.minusYears(20)),
                id);
        Funcionario f = new Funcionario();
        f.setNome("Instrutor teste");
        f.setCpf("22222222222");
        f.setValidadeCnh(hoje.minusDays(1));
        context.getBean(FuncionarioRepository.class).save(f);
        mvc.perform(
                        post("/transacoes")
                                .header("Authorization", "Bearer " + tokenAtendente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        caixa("SAIDA", "10", false)
                                                .replace(
                                                        "}",
                                                        ",\"vencimento\":\""
                                                                + hoje.plusDays(3)
                                                                + "\"}")))
                .andExpect(status().isCreated());
        mvc.perform(get("/alertas").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
        jdbc.update("update cliente set nascimento=null");
        jdbc.update("update funcionario set validade_cnh=null");
        jdbc.update("update transacao set pago=true");
        mvc.perform(get("/alertas").header("Authorization", "Bearer " + tokenAtendente))
                .andExpect(content().json("[]"));
    }

    @Test
    void corsAceitaSomenteOrigemConfigurada() throws Exception {
        mvc.perform(
                        options("/clientes")
                                .header("Origin", "http://localhost:4200")
                                .header("Access-Control-Request-Method", "POST")
                                .header(
                                        "Access-Control-Request-Headers",
                                        "Authorization,Content-Type"))
                .andExpect(status().isOk());
        mvc.perform(
                        options("/clientes")
                                .header("Origin", "https://origem-invalida.invalid")
                                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void funcionarioAdministrativoNaoPrecisaDeCnhMasInstrutorPrecisa() throws Exception {
        for (String cpf : List.of("11111111111", "22222222222")) {
            String body =
                    "{\"nome\":\"Administrativo\",\"cpf\":\""
                            + cpf
                            + "\",\"telefone\":\"4500000000\",\"cargo\":\"Administrativo\",\"numeroCnh\":\"\"}";
            mvc.perform(
                            post("/funcionarios")
                                    .header("Authorization", "Bearer " + tokenAtendente)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                    .andExpect(status().isCreated());
        }
        String base =
                "{\"nome\":\"Instrutor\",\"cpf\":\"33333333333\",\"telefone\":\"4500000000\",\"cargo\":\""
                    + " Instrutor \"";
        for (String extra :
                List.of(
                        "",
                        ",\"numeroCnh\":\"33333333333\"",
                        ",\"numeroCnh\":\"33333333333\",\"categoriaCnh\":\"B\"")) {
            mvc.perform(
                            post("/funcionarios")
                                    .header("Authorization", "Bearer " + tokenAtendente)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(base + extra + "}"))
                    .andExpect(status().isBadRequest());
        }
    }
}
