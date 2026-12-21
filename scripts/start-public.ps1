param([switch]$OpenBrowser, [switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
$workspace = Split-Path $PSScriptRoot -Parent
Push-Location $workspace
try {
    if (!(Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Install Docker Desktop first.' }
    docker info --format '{{.ServerVersion}}' | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Start Docker Desktop, then retry.' }
    if (!(Test-Path -LiteralPath '.env')) { & (Join-Path $PSScriptRoot 'init-env.ps1') }
    $arguments = @('compose', 'up', '-d', '--wait', '--wait-timeout', '240')
    if (!$SkipBuild) { $arguments += '--build' }
    & docker @arguments
    if ($LASTEXITCODE -ne 0) { throw 'Forsati services did not become healthy; no public tunnel started.' }
    $health = Invoke-RestMethod 'http://127.0.0.1:8080/actuator/health' -TimeoutSec 10
    if ($health.status -ne 'UP') { throw 'Backend health check failed.' }

    New-Item -ItemType Directory -Force -Path '.tools' | Out-Null
    $settings = Join-Path $workspace '.tools/public-tunnel.env'
    if (!(Test-Path -LiteralPath $settings)) {
        docker pull cloudflare/cloudflared:latest
        if ($LASTEXITCODE -ne 0) { throw 'Could not download the official Cloudflare tunnel image.' }
        $image = docker image inspect cloudflare/cloudflared:latest --format '{{index .RepoDigests 0}}'
        if ($LASTEXITCODE -ne 0 -or $image -notmatch '^cloudflare/cloudflared@sha256:[a-f0-9]{64}$') { throw 'Cannot resolve immutable tunnel image.' }
        [IO.File]::WriteAllText($settings, "TUNNEL_IMAGE=$image`n", (New-Object Text.UTF8Encoding $false))
    }
    docker compose --env-file $settings -f docker-compose.public.yml up -d --wait --wait-timeout 120
    if ($LASTEXITCODE -ne 0) { throw 'Public gateway/tunnel startup failed.' }
    $publicUrl = $null
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        $lines = docker compose --env-file $settings -f docker-compose.public.yml logs --no-color --tail 100 tunnel 2>&1
        $matches = [regex]::Matches(($lines -join "`n"), 'https://[a-z0-9-]+\.trycloudflare\.com')
        if ($matches.Count -gt 0) { $publicUrl = $matches[$matches.Count - 1].Value; break }
        Start-Sleep -Seconds 2
    }
    if (!$publicUrl) { throw 'Tunnel has no public URL yet; check the public tunnel logs.' }
    [IO.File]::WriteAllText((Join-Path $workspace '.tools/public-url.txt'), $publicUrl, (New-Object Text.UTF8Encoding $false))
    Write-Output "Forsati public URL: $publicUrl"
    Write-Output 'Keep this PC, Docker and Internet running. This temporary URL can change after a tunnel restart.'
    Write-Output 'To stop public access only: .\scripts\stop-public.ps1'
    if ($OpenBrowser) { Start-Process $publicUrl -WindowStyle Hidden }
} finally { Pop-Location }
