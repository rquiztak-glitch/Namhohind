import { readdir, readFile, stat } from "node:fs/promises";
import path from "node:path";
import process from "node:process";

const root = process.cwd();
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
      if (entry.name.toLowerCase().endsWith(".js") && !full.includes(`${path.sep}.github${path.sep}`)) jsFiles.push(full);
    }
  }
}

await walk(root);
htmlFiles.sort();
jsFiles.sort();

const failures = [];
let checkedReferences = 0;

function cleanReference(value) {
  const trimmed = value.trim();
  if (!trimmed || trimmed === "#" || /^(?:https?:|mailto:|tel:|data:|javascript:|blob:)/i.test(trimmed)) return null;
  if (/[<>]|\$\{|\{\{|\}\}/.test(trimmed)) return null;
  const withoutHash = trimmed.split("#", 1)[0].split("?", 1)[0];
  if (!withoutHash) return { file: null, fragment: trimmed.slice(1) };
  let decoded;
  try { decoded = decodeURIComponent(withoutHash); }
  catch { decoded = withoutHash; }
  return { file: decoded, fragment: trimmed.includes("#") ? trimmed.split("#").slice(1).join("#") : "" };
}

for (const htmlFile of htmlFiles) {
  const source = await readFile(htmlFile, "utf8");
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
    const relative = path.relative(root, target);
    if (relative.startsWith("..") || path.isAbsolute(relative)) {
      failures.push(`${path.relative(root, htmlFile)}: reference escapes repository: ${match[2]}`);
      continue;
    }
    try {
      const info = await stat(target);
      if (info.isDirectory()) {
        const indexFile = path.join(target, "index.html");
        const indexInfo = await stat(indexFile).catch(() => null);
        if (!indexInfo?.isFile()) failures.push(`${path.relative(root, htmlFile)}: directory has no index.html: ${match[2]}`);
      } else if (!info.isFile()) {
        failures.push(`${path.relative(root, htmlFile)}: not a file: ${match[2]}`);
      }
    } catch {
      failures.push(`${path.relative(root, htmlFile)}: missing local file: ${match[2]}`);
    }
  }
}

if (failures.length) {
  console.error(`Local reference check failed (${failures.length} issue(s), ${checkedReferences} reference(s) checked):`);
  for (const failure of failures) console.error(`- ${failure}`);
  process.exitCode = 1;
} else {
  console.log(`Local reference check passed: ${htmlFiles.length} HTML page(s), ${checkedReferences} local reference(s).`);
}

console.log(`Discovered ${jsFiles.length} JavaScript file(s) for syntax checks in CI.`);
