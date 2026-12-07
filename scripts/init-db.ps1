# Initialise les 5 bases et charge les donnees de demonstration (Windows PowerShell).
# Usage : .\scripts\init-db.ps1            (demande le mot de passe de l'utilisateur postgres)
param(
    [string]$PgUser = "postgres",
    [string]$PgHost = "localhost",
    [int]$PgPort = 5432
)
$ErrorActionPreference = "Stop"
$env:PGCLIENTENCODING = "UTF8"   # les fichiers SQL contiennent des accents

$psql = (Get-Command psql -ErrorAction SilentlyContinue).Source
if (-not $psql) {
    $psql = Get-ChildItem "C:\Program Files\PostgreSQL\*\bin\psql.exe" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $psql) { throw "psql introuvable : ajoutez le dossier bin de PostgreSQL au PATH." }

if (-not $env:PGPASSWORD) {
    $secure = Read-Host "Mot de passe PostgreSQL de '$PgUser'" -AsSecureString
    $env:PGPASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
}

Push-Location (Join-Path $PSScriptRoot "..\database")
try {
    $files = @(Get-ChildItem init\*.sql | Sort-Object Name) + @(Get-ChildItem seed\*.sql | Sort-Object Name)
    foreach ($file in $files) {
        Write-Host ">> $($file.Name)"
        & $psql -v ON_ERROR_STOP=1 -q -h $PgHost -p $PgPort -U $PgUser -d postgres -f $file.FullName
        if ($LASTEXITCODE -ne 0) { throw "Echec sur $($file.Name)" }
    }
    Write-Host "Bases initialisees." -ForegroundColor Green
}
finally {
    Pop-Location
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
