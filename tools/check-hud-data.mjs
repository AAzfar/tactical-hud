// Checks hud-data.js before it is merged to main (where installed HUDs download it from):
//   1. it passes the same validation the page applies to a downloaded copy (taken from index.html);
//   2. if the data differs from the base branch, its "dataVersion" is higher than the base branch's.
// Usage: node tools/check-hud-data.mjs [base-ref]     (base-ref defaults to origin/main)
import { execFileSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import vm from "node:vm";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
const baseRef = process.argv[2] || "origin/main";

// Pull the page's own parsing/validation functions out of index.html so there is one set of rules.
const html = readFileSync(join(root, "index.html"), "utf8");
const grab = re => {
  const m = html.match(re);
  if (!m) throw new Error(`index.html: could not find ${re}`);
  return m[0];
};
const fnSource = name => {
  const start = html.indexOf(`function ${name}(`);
  if (start < 0) throw new Error(`index.html: function ${name} not found`);
  let depth = 0;
  for (let i = html.indexOf("{", start); i < html.length; i++) {
    if (html[i] === "{") depth++;
    else if (html[i] === "}" && --depth === 0) return html.slice(start, i + 1);
  }
  throw new Error(`index.html: function ${name} is not closed`);
};
const sandbox = {};
vm.runInNewContext(
  [grab(/const MIN_HEROES = \d+;/), fnSource("parseJsonOrNull"), fnSource("parseHudDataJs"), fnSource("validateHudData"),
    "this.check = text => validateHudData(parseHudDataJs(text));"].join("\n"),
  sandbox
);

const errors = [];
const text = readFileSync(join(root, "hud-data.js"), "utf8");
const data = sandbox.check(text);
if (!data) errors.push("hud-data.js fails validation (see validateHudData in index.html): the HUD would ignore it.");

let base = null;
try {
  base = execFileSync("git", ["show", `${baseRef}:hud-data.js`], { cwd: root, encoding: "utf8", stdio: ["ignore", "pipe", "ignore"] });
} catch {
  console.log(`(no hud-data.js on ${baseRef}; skipping the dataVersion comparison)`);
}
if (data && base !== null) {
  const parsedBase = sandbox.parseHudDataJs(base) || {};
  const baseVersion = Number.isInteger(parsedBase.dataVersion) ? parsedBase.dataVersion : 0;
  const withoutVersion = d => JSON.stringify({ ...d, dataVersion: undefined });
  if (withoutVersion(data) !== withoutVersion(parsedBase) && data.dataVersion <= baseVersion) {
    errors.push(`hud-data.js changed but dataVersion is ${data.dataVersion} (${baseRef} has ${baseVersion}). ` +
      `Set it to ${baseVersion + 1}, or installed HUDs will never pick the change up.`);
  }
}

if (errors.length) {
  errors.forEach(e => console.error(`✗ ${e}`));
  process.exit(1);
}
console.log(`✓ hud-data.js ok: data v${data.dataVersion}, patch ${data.patch}, ${data.heroes.length} heroes, ${data.items.length} items`);
