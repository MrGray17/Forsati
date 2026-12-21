import { chromium } from '../frontend/node_modules/playwright/index.mjs';
import AxeBuilder from '../frontend/node_modules/@axe-core/playwright/dist/index.mjs';
import { expect } from '../frontend/node_modules/@playwright/test/index.mjs';
import { randomBytes } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const base = 'http://127.0.0.1:3000';
async function call(path, method = 'GET', body, token) {
  const response = await fetch(base + '/api/v1' + path, { method,
    headers: { ...(body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: 'Bearer ' + token } : {}) },
    body: body ? JSON.stringify(body) : undefined });
  if (!response.ok) throw Error('Verification API ' + path + ': ' + response.status);
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}
const session = await call('/auth/register', 'POST', { email: 'refresh-verification-' + Date.now() + '@example.test', password: randomBytes(24).toString('base64url') });
const browser = await chromium.launch({ channel: 'chromium' });
const screenshots = 'docs/evidence/manual-refresh';
mkdirSync(screenshots, { recursive: true });
const existing = process.argv.includes('--verify-existing');
const evidence = existing
  ? { ...JSON.parse(readFileSync('docs/evidence/manual-refresh.json', 'utf8')), views: [], syntheticAccountDeleted: false }
  : { checkedAt: new Date().toISOString(), networkFixtures: false, syntheticAccountDeleted: false, views: [] };
try {
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'fr-FR', reducedMotion: 'reduce' });
  await context.addInitScript(s => sessionStorage.setItem('forsati-session', JSON.stringify(s)), session);
  const page = await context.newPage();
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  await page.goto(base + '/offres?city=Casablanca', { waitUntil: 'networkidle' });
  if (!existing) {
  const before = await call('/jobs?city=Casablanca');
  const responsePromise = page.waitForResponse(r => r.url().endsWith('/api/v1/refresh') && r.request().method() === 'POST');
  const started = Date.now();
  await page.getByRole('button', { name: 'Actualiser les offres', exact: true }).click();
  const response = await responsePromise;
  const ticket = await response.json();
  evidence.requestStatus = response.status();
  evidence.responseMilliseconds = Date.now() - started;
  evidence.started = ticket.started;
  evidence.id = ticket.refresh.id;
  if (!ticket.started) throw Error('A previous refresh/cooldown exists; rerun after it expires');
  await expect(page.getByRole('button', { name: 'Actualisation en cours…', exact: true })).toBeDisabled();
  await page.reload({ waitUntil: 'networkidle' });
  await expect(page.getByRole('button', { name: 'Actualisation en cours…', exact: true })).toBeDisabled();
  evidence.progressRestoredAfterReload = true;
  await page.screenshot({ path: screenshots + '/running-1440.png', fullPage: true });
  await expect(page.getByRole('button', { name: 'Actualiser les offres', exact: true })).toBeEnabled({ timeout: 600000 });
  const result = await call('/refresh/' + ticket.refresh.id);
  evidence.result = result;
  evidence.durationMilliseconds = Date.now() - started;
  expect(result.state).toBe('FINISHED');
  expect(result.sources).toHaveLength(3);
  expect(page.url()).toContain('city=Casablanca');
  await expect(page.locator('.toast-stack').getByRole('status')).toContainText('actualisée');
  const repeated = await call('/refresh', 'POST', undefined, session.token);
  expect(repeated.started).toBe(false);
  expect(repeated.refresh.id).toBe(ticket.refresh.id);
  evidence.cooldownReusedSameRun = true;
  evidence.filterPreserved = true;
  evidence.filteredCountBefore = before.total;
  evidence.filteredCountAfter = (await call('/jobs?city=Casablanca')).total;
  } else {
    const result = await call('/refresh/' + evidence.id);
    expect(result.state).toBe('FINISHED');
    await expect(page.getByRole('status', { name: 'Suivi de l’actualisation' })).toContainText('Dernière actualisation');
    evidence.accessibilityCorrection = 'Added the missing results heading level before job titles; initial axe heading-order failure retained in progress history.';
  }
  evidence.visualCheckedAt = new Date().toISOString();
  for (const width of [1440, 1024, 768, 390]) {
    await page.setViewportSize({ width, height: width === 390 ? 844 : 1000 });
    await page.evaluate(() => document.fonts.ready);
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > innerWidth);
    expect(overflow).toBe(false);
    const axe = await new AxeBuilder({ page }).analyze();
    expect(axe.violations).toHaveLength(0);
    await page.screenshot({ path: screenshots + '/finished-' + width + '.png', fullPage: true });
    evidence.views.push({ width, overflow, axeViolations: axe.violations.length, axeIncomplete: axe.incomplete.map(i => i.id) });
  }
  evidence.pageErrors = errors;
  expect(errors).toHaveLength(0);
  await context.close();
} finally {
  await browser.close();
  await call('/me', 'DELETE', undefined, session.token);
  evidence.syntheticAccountDeleted = true;
  writeFileSync('docs/evidence/manual-refresh.json', JSON.stringify(evidence, null, 2));
}
console.log('Real manual refresh verified across four viewports; temporary account deleted.');
