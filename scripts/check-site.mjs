import { readdir, readFile, stat } from "node:fs/promises";
import path from "node:path";
import process from "node:process";

const root = process.cwd();
const siteOrigin = "https://namhohind.in";
const ignoredDirs = new Set([".git", "node_modules", ".next", "dist"]);
const htmlFiles = [];
const jsFiles = [];

async function walk(dir) {
  for (const entry of await readdir(dir, { withFileTypes: true })) {
    if (entry.isDirectory() && ignoredDirs.has(entry.name)) continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) await walk(full);
    else if (entry.isFile()) {
      if (entry.name.toLowerCase().endsWith(".html")) htmlFiles.push(full);
      if (entry.name.toLowerCase().endsWith(".js") && !full.includes(path.join(".github", ""))) jsFiles.push(full);
    }
  }
}

await walk(root);
htmlFiles.sort();
jsFiles.sort();

const failures = [];
let checkedReferences = 0;
let checkedFragments = 0;

function cleanReference(value) {
  const trimmed = value.trim();
  if (!trimmed || trimmed === "#" || /^(?:https?:|mailto:|tel:|data:|javascript:|blob:)/i.test(trimmed)) return null;
  if (/[<>]|\$\{|\{\{|\}\}/.test(trimmed)) return null;
  const withoutHash = trimmed.split("#", 1)[0].split("?", 1)[0];
  let fragment = trimmed.includes("#") ? trimmed.split("#").slice(1).join("#") : "";
  try { fragment = decodeURIComponent(fragment); } catch { /* Keep the original fragment. */ }
  if (!withoutHash) return { file: null, fragment };
  let decoded;
  try { decoded = decodeURIComponent(withoutHash); }
  catch { decoded = withoutHash; }
  return { file: decoded, fragment };
}

async function checkLocalFile(filePath, description) {
  const relative = path.relative(root, filePath);
  if (relative.startsWith("..") || path.isAbsolute(relative)) {
    failures.push(description + ": path escapes repository");
    return false;
  }
  try {
    const info = await stat(filePath);
    if (info.isDirectory()) {
      const indexFile = path.join(filePath, "index.html");
      const indexInfo = await stat(indexFile).catch(() => null);
      if (!indexInfo?.isFile()) {
        failures.push(description + ": directory has no index.html");
        return false;
      }
      return true;
    }
    if (!info.isFile()) {
      failures.push(description + ": not a file");
      return false;
    }
    return true;
  } catch {
    failures.push(description + ": missing local file");
    return false;
  }
}

// These hashes are application routes handled by JavaScript, not literal HTML anchors.
const virtualFragments = new Map([
  [path.resolve(root, "index.html"), new Set(["state-exams", "bharvanya-education"])],
]);

async function checkLocalFragment(filePath, fragment, description) {
  if (!fragment || !filePath.toLowerCase().endsWith(".html")) return;
  let target = filePath;
  try {
    if ((await stat(target)).isDirectory()) target = path.join(target, "index.html");
    const html = await readFile(target, "utf8");
    const attributes = [...html.matchAll(/\b(?:id|name)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))/gi)];
    const exists = attributes.some((match) => (match[1] ?? match[2] ?? match[3]) === fragment)
      || virtualFragments.get(path.resolve(target))?.has(fragment);
    checkedFragments++;
    if (!exists) failures.push(description + ": missing HTML fragment #" + fragment);
  } catch {
    // The file check above reports missing or unreadable targets.
  }
}

for (const htmlFile of htmlFiles) {
  const source = await readFile(htmlFile, "utf8");
  const images = [...source.matchAll(new RegExp("<img\\b[^>]*>", "gi"))];
  for (const image of images) {
    if (!new RegExp("\\balt\\s*=\\s*(['\"]).*?\\1", "i").test(image[0])) {
      failures.push(path.relative(root, htmlFile) + ": img element is missing an alt attribute");
    }
  }

  const refs = [...source.matchAll(/\b(?:href|src)\s*=\s*(["'])(.*?)\1/gi)];
  for (const match of refs) {
    const ref = cleanReference(match[2]);
    if (!ref) continue;
    checkedReferences++;
    const target = ref.file === null
      ? htmlFile
      : ref.file.startsWith("/")
        ? path.resolve(root, ref.file.slice(1) || "index.html")
        : path.resolve(path.dirname(htmlFile), ref.file);
    const description = path.relative(root, htmlFile) + ": " + match[2];
    if (await checkLocalFile(target, description)) {
      await checkLocalFragment(target, ref.fragment, description);
    }
  }
}

// Validate sitemap entries against the production site's local files.
try {
  const sitemap = await readFile(path.join(root, "sitemap.xml"), "utf8");
  const urlEntries = [...sitemap.matchAll(/<url>\s*([\s\S]*?)\s*<\/url>/gi)].map((match) => match[1]);
  const locations = urlEntries.map((entry) => entry.match(/<loc>\s*(.*?)\s*<\/loc>/i)?.[1]).filter(Boolean);
  if (!locations.length) failures.push("sitemap.xml: no <loc> entries found");
  if (locations.length !== new Set(locations).size) failures.push("sitemap.xml: duplicate <loc> URL found");
  for (const entry of urlEntries) {
    const lastmod = entry.match(/<lastmod>\s*(.*?)\s*<\/lastmod>/i)?.[1];
    const changefreq = entry.match(/<changefreq>\s*(.*?)\s*<\/changefreq>/i)?.[1];
    const priority = entry.match(/<priority>\s*(.*?)\s*<\/priority>/i)?.[1];
    if (lastmod && !/^\d{4}-\d{2}-\d{2}$/.test(lastmod)) failures.push("sitemap.xml: invalid lastmod date: " + lastmod);
    if (changefreq && !/^(?:always|hourly|daily|weekly|monthly|yearly|never)$/i.test(changefreq)) failures.push("sitemap.xml: invalid changefreq: " + changefreq);
    if (priority && (!Number.isFinite(Number(priority)) || Number(priority) < 0 || Number(priority) > 1)) failures.push("sitemap.xml: priority must be between 0.0 and 1.0: " + priority);
  }
  if (urlEntries.length !== locations.length) failures.push("sitemap.xml: a <url> entry is missing its <loc>");
  for (const location of locations) {
    try {
      const url = new URL(location);
      if (url.origin !== siteOrigin) {
        failures.push("sitemap.xml: unexpected URL origin: " + location);
        continue;
      }
      let pathname;
      try { pathname = decodeURIComponent(url.pathname); }
      catch { pathname = url.pathname; }
      const target = path.resolve(root, pathname.replace(/^\/+/, "") || "index.html");
      await checkLocalFile(target, "sitemap.xml: " + location);
    } catch {
      failures.push("sitemap.xml: invalid URL: " + location);
    }
  }
  console.log("Sitemap check: " + locations.length + " URL(s) inspected.");
} catch {
  failures.push("sitemap.xml: file is missing or unreadable");
}

try {
  const robots = await readFile(path.join(root, "robots.txt"), "utf8");
  if (!/^Sitemap:\s*https:\/\/namhohind\.in\/sitemap\.xml\s*$/im.test(robots)) {
    failures.push("robots.txt: expected sitemap declaration is missing");
  }
} catch {
  failures.push("robots.txt: file is missing or unreadable");
}

if (failures.length) {
  console.error("Site quality check failed (" + failures.length + " issue(s), " + checkedReferences + " local HTML reference(s), " + checkedFragments + " HTML fragment(s) checked):");
  for (const failure of failures) console.error("- " + failure);
  process.exitCode = 1;
} else {
  console.log("Site quality check passed: " + htmlFiles.length + " HTML page(s), " + checkedReferences + " local HTML reference(s), " + checkedFragments + " HTML fragment(s), sitemap and robots.txt.");
}

console.log("Discovered " + jsFiles.length + " JavaScript file(s) for syntax checks in CI.");
