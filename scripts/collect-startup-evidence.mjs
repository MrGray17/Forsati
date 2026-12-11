import { execFileSync } from 'node:child_process';
import { writeFile,readFile } from 'node:fs/promises';
const raw=execFileSync('docker',['compose','ps','--format','json'],{encoding:'utf8'}).trim();
const services=raw.startsWith('[')?JSON.parse(raw):raw.split(/\r?\n/).filter(Boolean).map(line=>JSON.parse(line));
const frontend=await fetch('http://localhost:3000/');
const health=await(await fetch('http://localhost:8080/actuator/health')).json();
const jobs=await(await fetch('http://localhost:3000/api/v1/jobs')).json();
const sources=await(await fetch('http://localhost:3000/api/v1/sources')).json();
const env=await readFile('.env','utf8');
const databaseUser=env.match(/^DATABASE_USER=(.*)$/m)?.[1].trim()||'forsati';
// Operator-only read-only verification, analogous to the backup checks; no application service gains DB access.
const counts=JSON.parse(execFileSync('docker',['compose','exec','-T','postgres','psql','-U',databaseUser,'-d','forsati','-tAc',"SELECT json_build_object('retainedRecords',(SELECT count(*) FROM jobs),'accounts',(SELECT count(*) FROM accounts),'sourceReports',(SELECT count(*) FROM ingestion_runs),'expired',(SELECT count(*) FROM jobs WHERE status='EXPIRED'))"],{encoding:'utf8'}).trim());
const report={checkedAt:new Date().toISOString(),frontendStatus:frontend.status,backendHealth:health.status,cspPresent:frontend.headers.has('content-security-policy'),activeJobCount:jobs.total,databaseCounts:counts,enabledSources:sources.filter(x=>x.enabled).length,services:services.map(x=>({name:x.Service,state:x.State,health:x.Health,publishers:x.Publishers}))};
await writeFile('docs/evidence/startup.json',JSON.stringify(report,null,2));
console.log(JSON.stringify(report));
if(frontend.status!==200||health.status!=='UP'||services.length!==5||services.some(x=>x.Health!=='healthy'))process.exitCode=1;
