$ErrorActionPreference='Stop'
$target=Join-Path (Split-Path $PSScriptRoot -Parent) '.env'
if(Test-Path -LiteralPath $target){throw '.env already exists; preserve existing configuration.'}
$rng=[Security.Cryptography.RandomNumberGenerator]::Create()
function New-Secret { $bytes=New-Object byte[] 32; $rng.GetBytes($bytes); return [Convert]::ToBase64String($bytes) }
$databaseSecret=New-Secret
$internalSecret=New-Secret
$content=@("DATABASE_USER=forsati", "DATABASE_PASSWORD=$databaseSecret", "INTERNAL_API_KEY=$internalSecret", "ADMIN_EMAIL=", "ADMIN_PASSWORD=", "") -join [Environment]::NewLine
[IO.File]::WriteAllText($target,$content)
$rng.Dispose()
Write-Output 'Local .env created with random secrets. Configure optional admin credentials before first startup.'
