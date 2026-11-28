# Publicação na AWS

O sistema pode ser publicado com Java 17, MySQL e Nginx em uma instância EC2. Backend e frontend usam o mesmo código em cada ambiente; banco, segredos e contas são configurados separadamente.

## Build

No backend, execute `mvnw clean verify`. No frontend, execute `npm ci` e `npm run build`. O JAR fica em `target/sgidebrito-0.0.1-SNAPSHOT.jar` e os arquivos estáticos em `dist/sgidebrito/browser`.

## Instância e banco

1. Configure uma EC2 t3.small com Ubuntu LTS, Java 17, MySQL e Nginx. Restrinja a porta SSH ao IP de administração. As portas públicas da aplicação são 80/443; MySQL e backend permanecem locais.
2. Crie o banco `sgi_debrito` e um usuário exclusivo da aplicação. Em banco novo, aplique `database/novo-banco.sql`. Em banco existente, valide backup e restauração e revise `database/migracao-original.sql` antes de aplicar alterações. O usuário da aplicação precisa de SELECT, INSERT, UPDATE e DELETE; migrações são executadas por uma conta administrativa.
3. Crie um usuário Linux `sgi` e a pasta `/opt/sgi-debrito`, com permissão para esse usuário. Copie o JAR para `/opt/sgi-debrito/backend.jar`.

## Backend

Crie `/etc/sgi-debrito.env` usando `deploy/ambiente.exemplo`. Configure conexão MySQL, `JWT_SECRET`, administrador inicial e a origem pública. A chave JWT pode ser gerada com `openssl rand -base64 32`. O arquivo com valores reais deve ter acesso restrito e permanecer fora do repositório.

Copie `deploy/sgi-debrito.service` para `/etc/systemd/system/sgi-debrito.service` e execute:

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now sgi-debrito
sudo systemctl status sgi-debrito
```

Os logs podem ser consultados com `sudo journalctl -u sgi-debrito`. Após criar o administrador inicial, retire `ADMIN_PASSWORD` do arquivo de ambiente. Reiniciar a aplicação não redefine uma senha existente.

## Frontend e HTTPS

Copie o conteúdo de `dist/sgidebrito/browser` para `/var/www/sgi-debrito`. Nessa saída, defina `config.js` como `window.SGI_API_URL = '/backend';`.

Adapte `deploy/nginx.conf` ao domínio utilizado, valide com `sudo nginx -t` e recarregue o Nginx. A rota `/backend/` encaminha requisições à API local; as demais rotas têm fallback para `index.html`.

O exemplo contém apenas o bloco HTTP inicial. Configure DNS, certificado e HTTPS antes de usar credenciais reais no acesso público. A configuração inicial também pode ser feita por túnel SSH local.

## Verificação do ambiente

Confirme login com duas contas reais, uma ADMIN e outra ATENDENTE, bloqueio do atendente em `/usuarios`, persistência dos cadastros, matrícula com crédito e receita, navegação direta nas telas, logout e retorno dos serviços após reinicialização.

A implantação de cada integrante deve ter sua URL pública e credenciais de avaliação próprias. A publicação individual, a EC2 em execução e o PDF com a URL ainda precisam de comprovação; a validação local não comprova deploy AWS.

## Referências

- [Grupos de segurança EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-security-groups.html)
- [MySQL no Ubuntu](https://documentation.ubuntu.com/server/how-to/databases/install-mysql/)
- [Proxy Nginx](https://nginx.org/en/docs/http/ngx_http_proxy_module.html)
- [Publicação Angular](https://angular.dev/tools/cli/deployment)
