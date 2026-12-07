# Respaldo en Windows. Requiere pg_dump en el PATH y la variable PGPASSWORD (o pgpass.conf).
param(
    [string]$Database = "bd_fragrances",
    [string]$User = "postgres",
    [string]$BackupDir = "$PSScriptRoot\..\backups",
    [int]$RetencionDias = 14
)
$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
$archivo = Join-Path $BackupDir ("{0}_{1}.dump" -f $Database, (Get-Date -Format "yyyyMMdd_HHmmss"))
& pg_dump -h localhost -U $User -Fc -f $archivo $Database
if ($LASTEXITCODE -ne 0) { throw "pg_dump fallo con codigo $LASTEXITCODE" }
Get-ChildItem $BackupDir -Filter "$($Database)_*.dump" |
    Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-$RetencionDias) } |
    Remove-Item
Write-Host "Respaldo creado: $archivo"
