param([Parameter(Mandatory)][string]$Url,[Parameter(Mandatory)][string]$Usuario,[Parameter(Mandatory)][securestring]$Senha)
$ErrorActionPreference='Stop'
if ($Url -notmatch '^jdbc:mysql://[^/]+/[^?]*_test(\?|$)') { throw 'Use exclusivamente banco com nome terminado em _test. Os testes recriam as tabelas desse banco.' }
$previousUrl=$env:TEST_DB_URL; $previousUser=$env:TEST_DB_USER; $previousPassword=$env:TEST_DB_PASSWORD
try {
 $env:TEST_DB_URL=$Url; $env:TEST_DB_USER=$Usuario
 $env:TEST_DB_PASSWORD=[Net.NetworkCredential]::new('', $Senha).Password
 Push-Location (Split-Path $PSScriptRoot)
 try { & .\mvnw.cmd clean verify '-Dspring.profiles.active=test,mysql'; if ($LASTEXITCODE -ne 0) { throw 'Os testes falharam. Confira o relatório do Maven.' } } finally { Pop-Location }
} finally { $env:TEST_DB_URL=$previousUrl; $env:TEST_DB_USER=$previousUser; $env:TEST_DB_PASSWORD=$previousPassword }
