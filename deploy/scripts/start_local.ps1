param(
    [string]$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path,
    [string]$JavaHome = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot",
    [string]$MavenHome = "D:\tools\apache-maven-3.9.9",
    [string]$MySqlBaseDir = "C:\Program Files\MySQL\MySQL Server 8.4",
    [string]$MySqlDataDir = "D:\mysql-data",
    [string]$DbName = "recruitment_system",
    [int]$BackendPort = 8080,
    [int]$FrontendPort = 5173,
    [int]$MySqlPort = 3306
)

$ErrorActionPreference = "Stop"

function Test-PortListening([int]$Port) {
    return [bool](Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue)
}

function Wait-Port([int]$Port, [int]$MaxSeconds = 120) {
    for ($i = 0; $i -lt $MaxSeconds; $i++) {
        if (Test-PortListening -Port $Port) { return $true }
        Start-Sleep -Seconds 1
    }
    return $false
}

function Ensure-Dir([string]$Path) {
    if (!(Test-Path $Path)) {
        New-Item -Path $Path -ItemType Directory | Out-Null
    }
}

Write-Host "ProjectRoot: $ProjectRoot"
$backendDir = Join-Path $ProjectRoot "backend"
$frontendDir = Join-Path $ProjectRoot "frontend"
$runtimeDir = Join-Path $ProjectRoot "deploy\.runtime"
Ensure-Dir $runtimeDir

$backendLog = Join-Path $backendDir "logs\backend-run.log"
$frontendLog = Join-Path $frontendDir "logs\frontend-run.log"
Ensure-Dir (Split-Path $backendLog -Parent)
Ensure-Dir (Split-Path $frontendLog -Parent)

$pids = [ordered]@{
    mysql = $null
    backend = $null
    frontend = $null
}

if (Test-PortListening -Port $MySqlPort) {
    Write-Host "MySQL already listening on $MySqlPort"
} else {
    $mysqld = Join-Path $MySqlBaseDir "bin\mysqld.exe"
    $mysql = Join-Path $MySqlBaseDir "bin\mysql.exe"
    if (!(Test-Path $mysqld)) { throw "mysqld.exe not found: $mysqld" }
    if (!(Test-Path $mysql)) { throw "mysql.exe not found: $mysql" }

    Ensure-Dir $MySqlDataDir
    $mysqlSystemTable = Join-Path $MySqlDataDir "mysql\user.ibd"
    if (!(Test-Path $mysqlSystemTable)) {
        Write-Host "Initializing MySQL data directory..."
        & $mysqld --initialize-insecure --basedir="$MySqlBaseDir" --datadir="$MySqlDataDir" --console | Out-Null
    }

    Write-Host "Starting MySQL..."
    $myArgs = @(
        "--basedir=`"C:/Program Files/MySQL/MySQL Server 8.4`"",
        "--datadir=$MySqlDataDir",
        "--port=$MySqlPort"
    )
    $myProc = Start-Process -FilePath $mysqld -ArgumentList $myArgs -PassThru
    $pids.mysql = $myProc.Id
    if (!(Wait-Port -Port $MySqlPort -MaxSeconds 40)) {
        throw "MySQL failed to listen on port $MySqlPort"
    }

    Write-Host "Creating database: $DbName"
    & $mysql --user=root --host=127.0.0.1 --port=$MySqlPort --execute="CREATE DATABASE IF NOT EXISTS $DbName DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" | Out-Null
}

if (Test-PortListening -Port $BackendPort) {
    Write-Host "Backend already listening on $BackendPort"
} else {
    $mvnCmd = Join-Path $MavenHome "bin\mvn.cmd"
    if (!(Test-Path $mvnCmd)) { throw "mvn.cmd not found: $mvnCmd" }
    if (!(Test-Path (Join-Path $JavaHome "bin\java.exe"))) { throw "java.exe not found under JAVA_HOME: $JavaHome" }

    Write-Host "Starting backend..."
    $backendCommand = @(
        "-NoProfile",
        "-Command",
        "`$env:JAVA_HOME='$JavaHome'; `$env:Path='$JavaHome\bin;'+`$env:Path; `$env:SPRING_FLYWAY_PLACEHOLDER_REPLACEMENT='false'; & '$mvnCmd' spring-boot:run *>> '$backendLog'"
    )
    $beProc = Start-Process -FilePath "powershell.exe" -WorkingDirectory $backendDir -ArgumentList $backendCommand -PassThru
    $pids.backend = $beProc.Id
    if (!(Wait-Port -Port $BackendPort -MaxSeconds 180)) {
        throw "Backend failed to listen on port $BackendPort. Check log: $backendLog"
    }
}

if (Test-PortListening -Port $FrontendPort) {
    Write-Host "Frontend already listening on $FrontendPort"
} else {
    Write-Host "Starting frontend..."
    $feProc = Start-Process -FilePath "cmd.exe" -WorkingDirectory $frontendDir -ArgumentList "/c","npm.cmd run dev -- --host 0.0.0.0 --port $FrontendPort >> $frontendLog 2>&1" -PassThru
    $pids.frontend = $feProc.Id
    if (!(Wait-Port -Port $FrontendPort -MaxSeconds 60)) {
        throw "Frontend failed to listen on port $FrontendPort. Check log: $frontendLog"
    }
}

$pidFile = Join-Path $runtimeDir "pids.json"
$pids | ConvertTo-Json | Set-Content -Path $pidFile -Encoding UTF8

Write-Host ""
Write-Host "Services are up:"
Write-Host "  Backend : http://127.0.0.1:$BackendPort"
Write-Host "  Frontend: http://127.0.0.1:$FrontendPort"
Write-Host "  MySQL   : 127.0.0.1:$MySqlPort"
Write-Host "PID file  : $pidFile"
