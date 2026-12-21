$ErrorActionPreference = 'Stop'
$workspace = Split-Path $PSScriptRoot -Parent
$settings = Join-Path $workspace '.tools/public-tunnel.env'
if (!(Test-Path -LiteralPath $settings)) { throw 'No public tunnel configuration exists.' }
Push-Location $workspace
try {
    docker compose --env-file $settings -f docker-compose.public.yml stop
    if ($LASTEXITCODE -ne 0) { throw 'Could not stop the public tunnel; inspect Docker Desktop.' }
    Write-Output 'Public access stopped. Local Forsati services and database remain available.'
} finally { Pop-Location }
