$ErrorActionPreference='Stop'
$workspaceRoot=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$stash=[IO.Path]::GetFullPath((Join-Path $workspaceRoot '.tools/scaffolding'))
if(!$stash.StartsWith($workspaceRoot+[IO.Path]::DirectorySeparatorChar)){throw 'Scaffolding destination escaped workspace'}
New-Item -ItemType Directory -Force -Path $stash | Out-Null
$names=@('foundation.mjs','backend.mjs','api.mjs','ml.mjs','scraper.mjs','frontend.mjs','admin.mjs','tests.mjs','infrastructure.mjs','fix-infra.py','fixes.mjs','repair.mjs','repair-encoding.py','refine.mjs','docs.mjs','diagrams.mjs','split-frontend.mjs','upgrade-jackson.mjs')
foreach($name in $names){
    $path=Join-Path $PSScriptRoot $name
    if(Test-Path -LiteralPath $path){
        $resolved=(Resolve-Path -LiteralPath $path).Path
        if(!$resolved.StartsWith($workspaceRoot+[IO.Path]::DirectorySeparatorChar)){throw 'Source escaped workspace'}
        Move-Item -LiteralPath $resolved -Destination $stash
    }
}
