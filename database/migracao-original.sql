-- Atualização ÚNICA do esquema original (Cliente, Funcionario, Usuario).
-- Faça backup, teste a restauração e valide numa cópia ANTES do banco real.
-- Se o esquema já foi alterado por outra versão, NÃO execute este script sem comparar as colunas.
-- MySQL confirma DDL automaticamente: uma falha não desfaz ALTERs anteriores.
DELIMITER $$
CREATE PROCEDURE sgi_validar_original_20261127()
BEGIN
 IF EXISTS (SELECT cpf FROM cliente WHERE cpf IS NOT NULL GROUP BY cpf HAVING COUNT(*) > 1)
 OR EXISTS (SELECT cpf FROM funcionario WHERE cpf IS NOT NULL GROUP BY cpf HAVING COUNT(*) > 1)
 OR EXISTS (SELECT LOWER(login) FROM usuario WHERE login IS NOT NULL GROUP BY LOWER(login) HAVING COUNT(*) > 1)
 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Há CPF ou login duplicado. Revise os dados com a equipe; nada deve ser apagado automaticamente.'; END IF;
 IF EXISTS (SELECT id FROM usuario WHERE papel IS NULL OR papel NOT IN ('ADMIN','ATENDENTE'))
 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Há perfil de usuário desconhecido. Defina a correspondência antes de migrar.'; END IF;
END$$
DELIMITER ;
CALL sgi_validar_original_20261127();
DROP PROCEDURE sgi_validar_original_20261127;
ALTER TABLE cliente ADD COLUMN nascimento DATE, ADD COLUMN categoria ENUM('A','AB','B'),
 ADD COLUMN saldo_aulas INT NOT NULL DEFAULT 0, ADD COLUMN ativo BIT NOT NULL DEFAULT b'1', ADD CONSTRAINT uk_cliente_cpf UNIQUE (cpf);
ALTER TABLE funcionario ADD COLUMN numero_cnh VARCHAR(255), ADD COLUMN validade_cnh DATE,
 ADD COLUMN ativo BIT NOT NULL DEFAULT b'1', ADD CONSTRAINT uk_funcionario_cpf UNIQUE (cpf), ADD CONSTRAINT uk_funcionario_cnh UNIQUE (numero_cnh);
ALTER TABLE usuario ADD COLUMN nome VARCHAR(255), ADD COLUMN ativo BIT NOT NULL DEFAULT b'1',
 ADD COLUMN versao_token BIGINT NOT NULL DEFAULT 0, MODIFY COLUMN papel ENUM('ADMIN','ATENDENTE'), ADD CONSTRAINT uk_usuario_login UNIQUE (login);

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
