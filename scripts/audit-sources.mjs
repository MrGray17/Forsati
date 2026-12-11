import { createHash } from 'node:crypto';
import { mkdir, writeFile } from 'node:fs/promises';

// Read-only policy audit. Never enables a source and never crawls job details.
const sources = [
  ['cih', 'https://recrutement.cihbank.ma/front-offres.html'],
  ['capgemini', 'https://www.capgemini.com/ma-en/careers/join-us/'],
  ['alten', 'https://jobs.smartrecruiters.com/ALTEN'],
  ['ocp', 'https://careers.ocpgroup.ma/fr'],
  ['orange', 'https://orange.jobs/fr/fr/afrique-moyen-orient/maroc'],
  ['stage', 'https://stage.ma/offres-stage'],
  ['stagiaires', 'https://www.stagiaires.ma/'],
  ['rekrute', 'https://www.rekrute.com/'],
  ['emploi', 'https://www.emploi.ma/'],
  ['emploi-public', 'https://emploi-public.ma/'],
];
const result = [];
for (const [id, listingUrl] of sources) {
  const robotsUrl = new URL('/robots.txt', listingUrl).href;
  const evidence = { id, listingUrl, robotsUrl, checkedAt: new Date().toISOString(), enabled: false, authorization: id === 'emploi' || id === 'alten' ? 'RESTRICTED' : 'PENDING_PERMISSION' };
  try {
    const response = await fetch(robotsUrl, { signal: AbortSignal.timeout(12000), redirect: 'follow', headers: { 'User-Agent': 'ForsatiPolicyAudit/1.0' } });
    const text = await response.text();
    Object.assign(evidence, { robotsStatus: response.status, resolvedUrl: response.url, sha256: createHash('sha256').update(text).digest('hex'), policyLines: text.split(/\r?\n/).filter(line => /^(User-agent|Disallow|Allow|Crawl-delay):/i.test(line)).slice(0, 35) });
  } catch (error) { evidence.error = error.name + ': ' + error.message; }
  result.push(evidence);
}
await mkdir('docs/evidence', { recursive: true });
await writeFile('docs/evidence/source-policy-audit.json', JSON.stringify(result, null, 2));
console.log(`Audited ${result.length} policies; all sources remain disabled.`);
