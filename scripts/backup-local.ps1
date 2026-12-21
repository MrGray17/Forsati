$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Security
$workspace = Split-Path $PSScriptRoot -Parent
$backupDir = Join-Path $workspace 'backups'
$identifier = [Guid]::NewGuid().ToString('N')
$containerFile = "/tmp/forsati-$identifier.dump"
$temporaryFile = Join-Path $backupDir "temporary-$identifier.dump"
$destination = Join-Path $backupDir ((Get-Date -Format 'yyyyMMdd-HHmmss') + "-$identifier.dump.dpapi")
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null
$databaseUser = 'forsati'
Get-Content -LiteralPath (Join-Path $workspace '.env') | ForEach-Object {
    if ($_ -match '^DATABASE_USER=(.+)$') { $databaseUser = $matches[1].Trim() }
}
Push-Location $workspace
try {
    docker compose exec -T postgres pg_dump -U $databaseUser -d forsati -Fc -f $containerFile
    if ($LASTEXITCODE -ne 0) { throw 'Database backup failed.' }
    docker compose cp "postgres:$containerFile" $temporaryFile
    if ($LASTEXITCODE -ne 0) { throw 'Cannot copy backup from the database container.' }
    $bytes = [IO.File]::ReadAllBytes($temporaryFile)
    $encrypted = [Security.Cryptography.ProtectedData]::Protect($bytes, $null, [Security.Cryptography.DataProtectionScope]::CurrentUser)
    [IO.File]::WriteAllBytes($destination, $encrypted)
    $verified = [Security.Cryptography.ProtectedData]::Unprotect([IO.File]::ReadAllBytes($destination), $null, [Security.Cryptography.DataProtectionScope]::CurrentUser)
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        if ([Convert]::ToBase64String($sha.ComputeHash($bytes)) -ne [Convert]::ToBase64String($sha.ComputeHash($verified))) { throw 'Encrypted backup roundtrip verification failed.' }
    } finally { $sha.Dispose() }
    Write-Output "Encrypted database backup verified: $destination"
    Write-Output 'Windows DPAPI: restore requires this Windows user account and its keys. Keep a separate secured off-device backup plan.'
} finally {
    if (Test-Path -LiteralPath $temporaryFile) { Remove-Item -LiteralPath $temporaryFile -Force }
    docker compose exec -T postgres rm -f $containerFile
    Pop-Location
}
