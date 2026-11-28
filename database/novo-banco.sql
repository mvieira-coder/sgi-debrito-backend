-- Execute dentro de um banco NOVO e vazio selecionado por você. Não apaga tabelas ou dados.
-- Não use este arquivo para atualizar um banco existente; consulte migracao-original.sql.
CREATE TABLE IF NOT EXISTS cliente (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(255), cpf VARCHAR(255), telefone VARCHAR(255), email VARCHAR(255),
 nascimento DATE, categoria ENUM('A','AB','B'), saldo_aulas INT NOT NULL DEFAULT 0, ativo BIT NOT NULL DEFAULT b'1',
 CONSTRAINT uk_cliente_cpf UNIQUE (cpf)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS funcionario (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(255), cpf VARCHAR(255), telefone VARCHAR(255), email VARCHAR(255),
 cargo VARCHAR(255), categoria_cnh VARCHAR(255), numero_cnh VARCHAR(255), validade_cnh DATE, ativo BIT NOT NULL DEFAULT b'1',
 CONSTRAINT uk_funcionario_cpf UNIQUE (cpf), CONSTRAINT uk_funcionario_cnh UNIQUE (numero_cnh)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS usuario (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(255), login VARCHAR(255), senha VARCHAR(255),
 papel ENUM('ADMIN','ATENDENTE'), ativo BIT NOT NULL DEFAULT b'1', versao_token BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT uk_usuario_login UNIQUE (login)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS veiculo (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, placa VARCHAR(255), modelo VARCHAR(255), ano INT,
 categoria ENUM('A','AB','B'), disponivel BIT NOT NULL DEFAULT b'1', ativo BIT NOT NULL DEFAULT b'1',
 CONSTRAINT uk_veiculo_placa UNIQUE (placa)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS matricula (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, cliente_id BIGINT NOT NULL,
 categoria ENUM('A','AB','B') NOT NULL, pacote VARCHAR(255) NOT NULL, carga_horaria INT NOT NULL,
 valor DECIMAL(12,2) NOT NULL, data DATE NOT NULL,
 CONSTRAINT fk_matricula_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
 CONSTRAINT ck_matricula_valor CHECK (valor > 0), CONSTRAINT ck_matricula_carga CHECK (carga_horaria > 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS transacao (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, descricao VARCHAR(255) NOT NULL, valor DECIMAL(12,2) NOT NULL,
 tipo VARCHAR(255) NOT NULL, data DATE NOT NULL, vencimento DATE, pago BIT NOT NULL DEFAULT b'1',
 cliente_id BIGINT, funcionario_id BIGINT, matricula_id BIGINT,
 CONSTRAINT fk_transacao_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
 CONSTRAINT fk_transacao_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
 CONSTRAINT fk_transacao_matricula FOREIGN KEY (matricula_id) REFERENCES matricula(id),
 CONSTRAINT uk_transacao_matricula UNIQUE (matricula_id),
 CONSTRAINT ck_transacao_valor CHECK (valor > 0), CONSTRAINT ck_transacao_tipo CHECK (tipo IN ('ENTRADA','SAIDA'))
) ENGINE=InnoDB;
