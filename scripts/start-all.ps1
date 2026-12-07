# Demarre tous les services RecoIA dans l'ordre, chacun dans sa propre fenetre (Windows).
#   .\scripts\start-all.ps1 -Build    compile puis demarre
#   .\scripts\start-all.ps1           demarre sans recompiler
param([switch]$Build)
$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent

if ($Build) {
    mvn -f "$root\backend\pom.xml" clean package -DskipTests
    if ($LASTEXITCODE -ne 0) { throw "La compilation a echoue : voir les lignes [ERROR] ci-dessus." }
}

function Start-RecoiaService([string]$Name) {
    $jar = Get-ChildItem "$root\backend\$Name\target\$Name-*.jar" -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if (-not $jar) { throw "Jar introuvable pour $Name : lancez .\scripts\start-all.ps1 -Build" }
    Write-Host ">> $Name"
    $command = "`$host.UI.RawUI.WindowTitle = '$Name'; java -Xmx300m -jar '$($jar.FullName)'"
    Start-Process powershell -WorkingDirectory "$root\backend\$Name" -ArgumentList "-NoExit", "-Command", $command
}

function Wait-Port([int]$Port, [string]$Name) {
    $deadline = (Get-Date).AddSeconds(150)
    while ((Get-Date) -lt $deadline) {
        $client = New-Object System.Net.Sockets.TcpClient
        try { $client.Connect("localhost", $Port); Write-Host "   $Name pret (port $Port)"; return }
        catch { Start-Sleep -Seconds 2 }
        finally { $client.Dispose() }
    }
    throw "$Name ne repond pas sur le port $Port : consultez sa fenetre."
}

Start-RecoiaService "config-service";    Wait-Port 8888 "config-service"
Start-RecoiaService "discovery-service"; Wait-Port 8761 "discovery-service"

$business = [ordered]@{
    "user-service" = 8081; "catalog-service" = 8082; "interaction-service" = 8083
    "recommendation-service" = 8084; "analytics-service" = 8085
}
foreach ($name in $business.Keys) { Start-RecoiaService $name }
foreach ($name in $business.Keys) { Wait-Port $business[$name] $name }

Start-RecoiaService "api-gateway"; Wait-Port 8080 "api-gateway"

Write-Host ""
Write-Host "Backend demarre. Attendez environ 20 secondes (enregistrement Eureka : http://localhost:8761)." -ForegroundColor Green
Write-Host "Puis, dans frontend\recoia-angular : npm ci ; npm start   -> http://localhost:4200"
