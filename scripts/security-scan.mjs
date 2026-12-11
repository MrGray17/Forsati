import { readFile, writeFile, mkdir } from 'node:fs/promises';

const bom = JSON.parse(await readFile('target/bom.json', 'utf8'));
const components = (bom.components ?? []).filter(c => c.group && c.version && !c.group.startsWith('ma.forsati'));
const queries = components.map(c => ({ package: { ecosystem: 'Maven', name: `${c.group}:${c.name}` }, version: c.version }));
const report = { checkedAt: new Date().toISOString(), scanner: 'OSV querybatch', components: components.length, results: [], status: 'PENDING' };
try {
  for (let offset = 0; offset < queries.length; offset += 100) {
    const response = await fetch('https://api.osv.dev/v1/querybatch', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ queries: queries.slice(offset, offset + 100) }), signal: AbortSignal.timeout(45000) });
    if (!response.ok) throw new Error(`OSV HTTP ${response.status}`);
    const body = await response.json();
    body.results.forEach((result, i) => { if (result.vulns?.length) report.results.push({ component: queries[offset+i], vulnerabilities: result.vulns }); });
  }
  report.status = report.results.length ? 'FINDINGS_REQUIRE_REVIEW' : 'NO_KNOWN_FINDINGS_IN_RESPONSE';
} catch (error) { report.status = 'SCAN_INCOMPLETE'; report.error = error.message; }
await mkdir('docs/evidence', { recursive: true });
await writeFile('docs/evidence/java-dependency-scan.json', JSON.stringify(report, null, 2));
console.log(JSON.stringify(report));
if (report.status === 'SCAN_INCOMPLETE' || report.results.length) process.exitCode = 1;
