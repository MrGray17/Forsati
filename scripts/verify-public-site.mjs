import { chromium } from '../frontend/node_modules/playwright/index.mjs';
import AxeBuilder from '../frontend/node_modules/@axe-core/playwright/dist/index.mjs';
import { expect } from '../frontend/node_modules/@playwright/test/index.mjs';
import { cvFixture } from '../frontend/e2e/pdf-fixture.ts';
import { readFileSync, mkdirSync, writeFileSync } from 'node:fs';
import { randomBytes } from 'node:crypto';

const base = readFileSync('.tools/public-url.txt', 'utf8').trim();
if (!/^https:\/\/[a-z0-9-]+\.trycloudflare\.com$/.test(base)) throw Error('Unexpected public tunnel URL');
const report = { checkedAt: new Date().toISOString(), baseURL: base, networkFixtures: false, views: [] };
let session, browser;
async function call(path, method = 'GET', body) {
  const response = await fetch(base + '/api/v1' + path, { method, headers: {
    ...(body ? { 'Content-Type': 'application/json' } : {}),
    ...(session ? { Authorization: 'Bearer ' + session.token } : {}) }, body: body ? JSON.stringify(body) : undefined });
  if (!response.ok) throw Error('Public API ' + path + ': ' + response.status);
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}
try {
  const response = await fetch(base, { signal: AbortSignal.timeout(30000) });
  expect(response.status).toBe(200);
  for (const name of ['content-security-policy', 'strict-transport-security', 'x-content-type-options'])
    expect(response.headers.get(name)).toBeTruthy();
  report.securityHeaders = true;
  report.publicAdminBlocked = (await fetch(base + '/api/v1/admin/sources')).status === 403;
  report.internalBlocked = (await fetch(base + '/internal/v1/policies/cih')).status === 404;
  report.actuatorBlocked = (await fetch(base + '/actuator/health')).status === 404;
  report.refreshRequiresLogin = (await fetch(base + '/api/v1/refresh', { method: 'POST' })).status === 401;
  expect(report.publicAdminBlocked && report.internalBlocked && report.actuatorBlocked && report.refreshRequiresLogin).toBe(true);
  const jobs = await call('/jobs?size=12');
  expect(jobs.total).toBeGreaterThan(0);
  report.availableJobs = jobs.total;
  session = await call('/auth/register', 'POST', { email: 'public-verification-' + Date.now() + '@example.test', password: randomBytes(24).toString('base64url') });
  const form = new FormData();
  form.set('consent', 'true');
  form.set('file', new Blob([cvFixture()], { type: 'application/pdf' }), 'synthetic-verification.pdf');
  const cv = await fetch(base + '/api/v1/me/cv', { method: 'POST', headers: { Authorization: 'Bearer ' + session.token }, body: form });
  expect(cv.status).toBe(200);
  const extraction = await cv.json();
  expect(extraction.skills.map(s => s.name)).toEqual(['Java', 'SQL', 'Docker']);
  report.syntheticPdfReview = true;
  const profile = await call('/me/profile');
  expect(profile.data.skills).toHaveLength(0);
  report.extractionDidNotSaveProfile = true;

  browser = await chromium.launch({ channel: 'chromium' });
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'fr-FR', reducedMotion: 'reduce' });
  await context.addInitScript(s => sessionStorage.setItem('forsati-session', JSON.stringify(s)), session);
  const page = await context.newPage();
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  await page.goto(base + '/offres', { waitUntil: 'networkidle' });
  await expect(page.locator('.job-card')).toHaveCount(12);
  await page.getByRole('combobox', { name: 'Ville', exact: true }).selectOption('Casablanca');
  await page.getByRole('button', { name: 'Rechercher', exact: true }).click();
  await expect(page).toHaveURL(url => url.searchParams.get('city') === 'Casablanca');
  await expect(page.locator('.job-card').first()).toBeVisible();
  await page.getByRole('checkbox', { name: /Comparer cette opportunité/ }).nth(0).check();
  await page.getByRole('checkbox', { name: /Comparer cette opportunité/ }).nth(1).check();
  await page.getByRole('button', { name: 'Comparer', exact: true }).click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await page.keyboard.press('Escape');
  await expect(page.getByRole('dialog')).toBeHidden();
  const title = await page.locator('.job-card h3').first().innerText();
  await page.getByRole('button', { name: 'Enregistrer : ' + title, exact: true }).click();
  await expect(page.getByRole('button', { name: 'Retirer des favoris : ' + title, exact: true })).toHaveAttribute('aria-pressed', 'true');
  await page.reload({ waitUntil: 'networkidle' });
  await expect(page.getByRole('button', { name: 'Retirer des favoris : ' + title, exact: true })).toHaveAttribute('aria-pressed', 'true');
  await page.getByRole('button', { name: 'Retirer des favoris : ' + title, exact: true }).click();
  report.realFilterCompareAndFavoritePersistence = true;
  mkdirSync('docs/evidence/public-site', { recursive: true });
  for (const width of [1440, 1024, 768, 390]) {
    await page.setViewportSize({ width, height: width === 390 ? 844 : 1000 });
    await page.evaluate(() => document.fonts.ready);
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > innerWidth);
    expect(overflow).toBe(false);
    const axe = await new AxeBuilder({ page }).analyze();
    expect(axe.violations).toHaveLength(0);
    await page.screenshot({ path: 'docs/evidence/public-site/opportunities-' + width + '.png', fullPage: true });
    report.views.push({ width, overflow, axeViolations: axe.violations.length, axeIncomplete: axe.incomplete.map(i => i.id) });
  }
  expect(errors).toHaveLength(0);
  report.pageErrors = errors;
  report.status = 'VERIFIED';
} finally {
  if (browser) await browser.close();
  if (session) { await call('/me', 'DELETE'); report.syntheticAccountDeleted = true; }
  writeFileSync('docs/evidence/public-site.json', JSON.stringify(report, null, 2));
}
console.log('Public HTTPS site verified: auth boundaries, real data, PDF isolation, filter/compare/favorites and four viewports.');
