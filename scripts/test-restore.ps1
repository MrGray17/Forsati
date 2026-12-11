$ErrorActionPreference='Stop'
$container='forsati-test-db'
$restore='forsati_restore_check_20261211'
docker exec $container pg_dump -U forsati -d forsati_test -Fc -f /tmp/forsati-test-restore.dump
if($LASTEXITCODE -ne 0){throw 'Isolated test database dump failed'}
docker exec $container createdb -U forsati $restore
if($LASTEXITCODE -ne 0){throw 'Restore database must be new; inspect the existing name before reuse'}
docker exec $container pg_restore -U forsati -d $restore --no-owner /tmp/forsati-test-restore.dump
if($LASTEXITCODE -ne 0){throw 'Restore failed'}
$query="SELECT json_build_object('jobs',(SELECT count(*) FROM jobs),'sources',(SELECT count(*) FROM sources),'work',(SELECT count(*) FROM classification_work),'accounts',(SELECT count(*) FROM accounts),'profiles',(SELECT count(*) FROM profiles),'migrationVersion',(SELECT max(version) FROM flyway_schema_history))"
$original=docker exec $container psql -U forsati -d forsati_test -tAc $query
$restored=docker exec $container psql -U forsati -d $restore -tAc $query
if($original -ne $restored){throw 'Restored counts/version differ from isolated source'}
$evidence=@{checkedAt=[DateTime]::UtcNow.ToString('o');scope='Isolated synthetic test database only';format='PostgreSQL custom pg_dump/pg_restore';sourceCounts=($original|ConvertFrom-Json);restoredCounts=($restored|ConvertFrom-Json);status='VERIFIED_COUNTS_AND_SCHEMA_VERSION';database=$restore}
$destination=Join-Path (Split-Path $PSScriptRoot -Parent) 'docs/evidence/backup-restore.json'
[IO.File]::WriteAllText($destination,($evidence|ConvertTo-Json -Depth 5))
Write-Output 'Isolated PostgreSQL restore verified by table counts and Flyway schema version.'
