# =============================================================
# Script de teste do Sistema de Estacionamento
# Faz: cria banco se necessario, compila com Maven local, executa.
# Uso: powershell -ExecutionPolicy Bypass -File .\testar.ps1
# =============================================================

$ErrorActionPreference = "Stop"

$projectDir = "C:\Sistema de estacionamento"
$javaHome   = "C:\Program Files\Zulu\zulu-17"
$mavenHome  = Join-Path $projectDir "tools\apache-maven-3.9.9"
$psqlExe    = "C:\PostgreSQL\bin\psql.exe"
$pgUser     = "postgres"
$dbName     = "estacionamento"

Set-Location $projectDir

# 1. Senha do Postgres -----------------------------------------------------
if (-not $env:PGPASSWORD) {
    $secure = Read-Host "Senha do usuario '$pgUser' do PostgreSQL" -AsSecureString
    $bstr   = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    $env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
}

# 2. Cria banco se nao existir ---------------------------------------------
Write-Host ""
Write-Host "=== Verificando banco '$dbName' ===" -ForegroundColor Cyan
$exists = & $psqlExe -h localhost -U $pgUser -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$dbName'"
if ($exists -ne "1") {
    Write-Host "Banco nao existe, criando..." -ForegroundColor Yellow
    & $psqlExe -h localhost -U $pgUser -d postgres -c "CREATE DATABASE $dbName"
} else {
    Write-Host "Banco ja existe." -ForegroundColor Green
}

# 3. (Opcional) aplicar schema.sql -----------------------------------------
$apply = Read-Host "Aplicar sql\schema.sql agora (apaga as tabelas existentes)? [s/N]"
if ($apply -eq "s" -or $apply -eq "S") {
    & $psqlExe -h localhost -U $pgUser -d $dbName -f "$projectDir\sql\schema.sql"
    Write-Host "Schema aplicado." -ForegroundColor Green
}

# 4. Configura ambiente para o Maven ---------------------------------------
$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$mavenHome\bin;$env:Path"

# Repassa user/senha do banco para o JPAUtil via variaveis de ambiente
$env:PG_USER = $pgUser
$env:PG_PASSWORD = $env:PGPASSWORD

# 5. Compila ---------------------------------------------------------------
Write-Host ""
Write-Host "=== Compilando ===" -ForegroundColor Cyan
& "$mavenHome\bin\mvn.cmd" -q clean package
if ($LASTEXITCODE -ne 0) { Write-Host "Falha na compilacao." -ForegroundColor Red; exit 1 }

# 6. Executa ---------------------------------------------------------------
Write-Host ""
Write-Host "=== Iniciando o sistema (digite '0' no menu para sair) ===" -ForegroundColor Cyan
& "$mavenHome\bin\mvn.cmd" -q exec:java
