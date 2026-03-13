param(
    [string]$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path,
    [switch]$StopMySql,
    [int]$BackendPort = 8080,
    [int]$FrontendPort = 5173,
    [int]$MySqlPort = 3306
)

$ErrorActionPreference = "Continue"

function Stop-ByPid([Nullable[int]]$ProcId, [string]$Name) {
    if ($null -eq $ProcId) { return }
    $proc = Get-Process -Id $ProcId -ErrorAction SilentlyContinue
    if ($proc) {
        Stop-Process -Id $ProcId -Force -ErrorAction SilentlyContinue
        Write-Host "Stopped $Name by PID: $ProcId"
    }
}

function Stop-ByPort([int]$Port, [string]$Name) {
    $listeners = Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue
    foreach ($l in $listeners) {
        Stop-Process -Id $l.OwningProcess -Force -ErrorAction SilentlyContinue
        Write-Host "Stopped $Name by port $Port (PID $($l.OwningProcess))"
    }
}

$pidFile = Join-Path $ProjectRoot "deploy\.runtime\pids.json"
if (Test-Path $pidFile) {
    $pids = Get-Content $pidFile -Raw | ConvertFrom-Json
    Stop-ByPid -ProcId $pids.frontend -Name "frontend"
    Stop-ByPid -ProcId $pids.backend -Name "backend"
    if ($StopMySql) {
        Stop-ByPid -ProcId $pids.mysql -Name "mysql"
    }
}

Stop-ByPort -Port $FrontendPort -Name "frontend"
Stop-ByPort -Port $BackendPort -Name "backend"
if ($StopMySql) {
    Stop-ByPort -Port $MySqlPort -Name "mysql"
}

Write-Host "Stop script finished."
