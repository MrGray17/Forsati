param([ValidateSet('backend','ml','scraper')][string]$Service='backend')
$ErrorActionPreference='Stop'
$workspace=Split-Path $PSScriptRoot -Parent
Get-Content -LiteralPath (Join-Path $workspace '.env') | ForEach-Object {
    if($_ -match '^([A-Z_]+)=(.*)$'){[Environment]::SetEnvironmentVariable($matches[1],$matches[2],'Process')}
}
$runtime=Join-Path $workspace '.tools/runtime'
New-Item -ItemType Directory -Force -Path $runtime | Out-Null
$artifact=Join-Path $workspace "$Service-service/target/$Service-service-1.0.0-SNAPSHOT.jar"
if(!(Test-Path -LiteralPath $artifact)){throw 'Run .\mvnw.cmd verify first.'}
$copy=Join-Path $runtime "$Service.jar"
Copy-Item -LiteralPath $artifact -Destination $copy
java -jar $copy
exit $LASTEXITCODE
