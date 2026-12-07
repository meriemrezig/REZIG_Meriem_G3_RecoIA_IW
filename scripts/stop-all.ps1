# Arrete les services RecoIA (processus qui ecoutent sur les ports du projet).
$ports = 8888, 8761, 8080, 8081, 8082, 8083, 8084, 8085
foreach ($port in $ports) {
    Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique |
        ForEach-Object {
            $process = Get-Process -Id $_ -ErrorAction SilentlyContinue
            if ($process -and $process.ProcessName -eq "java") {
                Write-Host "Arret du port $port (PID $_)"
                Stop-Process -Id $_ -Force
            }
        }
}
