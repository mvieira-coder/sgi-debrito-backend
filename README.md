# SIGA-Drive — SGI-Debrito

**Demandante:** Autoescola Debrito.

**Integrantes:** Matheus Vieira e Jonas Vittor.

## Problema e solução

A autoescola precisa centralizar o controle de alunos, instrutores, veículos e finanças. O sistema reúne os cadastros, as matrículas e o caixa, com acesso por login.

## Tecnologias

Java 17, Spring Boot 4.1.1, Maven 3.9.16, MySQL 9.4 e Angular 19.2.25.

## Como executar no Windows

### 1. Pré-requisitos

Instale JDK 17, MySQL Server com Workbench e Node.js 22 com npm. Abra a pasta do backend no IntelliJ como projeto Maven.

### 2. Preparar o banco

No MySQL Workbench, conecte-se ao servidor local e execute:

```sql
CREATE DATABASE IF NOT EXISTS sgi_debrito_prototipo CHARACTER SET utf8mb4;
```

No painel **Schemas**, atualize a lista e dê dois cliques em `sgi_debrito_prototipo`. Abra o arquivo [`database/novo-banco.sql`](database/novo-banco.sql) e execute o script completo nesse banco.

### 3. Configurar e iniciar o backend

No terminal **PowerShell**, dentro da pasta do backend, execute o bloco abaixo. Informe a senha do MySQL e escolha a senha do administrador.

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/sgi_debrito_prototipo'
$env:DB_USER = 'root'
$senhaBanco = Read-Host 'Senha do MySQL' -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $senhaBanco).Password
$chave = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($chave)
$env:JWT_SECRET = [Convert]::ToBase64String($chave)
$env:ADMIN_EMAIL = 'admin@prototipo.local'
$senhaAdmin = Read-Host 'Crie a senha do administrador (8 a 72 caracteres ASCII)' -AsSecureString
$env:ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $senhaAdmin).Password
.\mvnw.cmd spring-boot:run
```

Se necessário, ajuste o usuário `root` e a porta `3306` conforme sua instalação do MySQL. Mantenha o terminal aberto. **A API executa em `http://localhost:8080`.**

### 4. Iniciar o frontend e acessar

Em outro terminal, abra a pasta do [frontend](https://github.com/mvieira-coder/sgi-debrito-frontend) e execute:

```powershell
npm.cmd ci
npm.cmd start
```

Acesse **`http://localhost:4200`**. Entre com **`admin@prototipo.local`** e a senha escolhida no passo 3. A conta é criada na primeira execução; depois, mantém a senha cadastrada.

## Evidências de funcionamento

- [Cadastro de alunos](docs/evidencias/alunos.png).
- [Matrícula](docs/evidencias/matriculas.png).
- [Caixa](docs/evidencias/caixa.png).
