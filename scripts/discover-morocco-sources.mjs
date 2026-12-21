import { readFileSync, writeFileSync, mkdirSync } from "node:fs";
import { createHash } from "node:crypto";
const seeds = readFileSync(
  "docs/evidence/morocco-source-candidates.psv",
  "utf8",
)
  .replace(/^\uFEFF/, "")
  .split(/\r?\n/)
  .filter((l) => l && !l.startsWith("#"))
  .map((l) => {
    const [name, url, category, scope] = l.split("|");
    return { name, url, category, scope };
  });
let next = 0;
const results = [];
const previous = (() => {
  try {
    return JSON.parse(
      readFileSync("docs/evidence/morocco-source-discovery.json", "utf8"),
    ).sources;
  } catch {
    return [];
  }
})();
async function request(url, method) {
  try {
    const r = await fetch(url, {
      method,
      redirect: "manual",
      signal: AbortSignal.timeout(12000),
      headers: { "User-Agent": "ForsatiPolicyAudit/1.0" },
    });
    const result = {
      status: r.status,
      location: r.headers.get("location"),
      contentType: r.headers.get("content-type"),
    };
    if (method === "GET") {
      const body = await r.text();
      result.sha256 = createHash("sha256").update(body).digest("hex");
      result.rules = body
        .split(/\r?\n/)
        .filter((l) => /^(User-agent|Allow|Disallow|Crawl-delay):/i.test(l))
        .slice(0, 120);
      result.empty = body.length === 0;
    }
    return result;
  } catch (e) {
    return { error: e.cause?.code ?? e.name };
  }
}
function write() {
  writeFileSync(
    "docs/evidence/morocco-source-discovery.json",
    JSON.stringify(
      {
        checkedAt: new Date().toISOString(),
        method:
          "Curated search-discovered career pages and candidate homepages; public robots GET and page HEAD only. HTTP success is not permission or proof of current jobs. No candidate/private pages or job descriptions collected by this inventory.",
        sources: results.sort((a, b) => a.name.localeCompare(b.name)),
      },
      null,
      2,
    ),
  );
}
await Promise.all(
  Array.from({ length: 4 }, async () => {
    while (next < seeds.length) {
      const seed = seeds[next++];
      const old = previous.find((s) => s.url === seed.url);
      if (old && !process.env.RECHECK_DISCOVERY) {
        results.push(old);
        continue;
      }
      const robots = await request(
        new URL("/robots.txt", seed.url).href,
        "GET",
      );
      await new Promise((r) => setTimeout(r, 1500));
      const page = await request(seed.url, "HEAD");
      const status = page.error
        ? "NETWORK_OR_TLS_BLOCK"
        : page.status === 403 || page.status === 429
          ? "ACCESS_RESTRICTED"
          : page.status >= 300 && page.status < 400
            ? "REDIRECT_REVIEW_REQUIRED"
            : page.status === 200
              ? "ACCESSIBLE_REVIEW_REQUIRED"
              : "HTTP_REVIEW_REQUIRED";
      results.push({
        ...seed,
        checkedAt: new Date().toISOString(),
        page,
        robots,
        status,
        enabled: false,
        permission: null,
        adapter: null,
        notes:
          seed.scope === "homepage"
            ? "Candidate organization homepage: ownership and exact career listing still need verification."
            : seed.scope === "candidate"
              ? "Candidate address; current Moroccan job coverage still needs verification."
              : "Discovered career/feed/directory page; rules and content require source-specific review.",
      });
      write();
      console.log(results.length + "/" + seeds.length, seed.name, status);
    }
  }),
);
write();
console.log("Inventory complete:", results.length);
