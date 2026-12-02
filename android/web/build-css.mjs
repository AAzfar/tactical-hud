// Regenerates hud.css (the APK's offline Tailwind stylesheet) from ../../index.html.
// Run after changing classes in index.html:   node android/web/build-css.mjs
// It writes hud.css plus hud.css.stamp (a hash of index.html); the Gradle build warns
// when the stamp no longer matches, i.e. when hud.css may be missing new classes.
import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import { existsSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const html = join(here, "../../index.html");
const out = join(here, "hud.css");
const args = ["--yes", "tailwindcss@3.4.17", "-c", join(here, "tailwind.config.js"), "-i", join(here, "input.css"), "-o", out, "--minify"];

// Run npm's npx through this same node binary (no shell, so paths are passed verbatim).
const npxCli = [
  join(dirname(process.execPath), "node_modules/npm/bin/npx-cli.js"),
  join(dirname(process.execPath), "../lib/node_modules/npm/bin/npx-cli.js"),
].find(existsSync);
if (npxCli) {
  execFileSync(process.execPath, [npxCli, ...args], { stdio: "inherit", cwd: here.startsWith("\\\\") ? process.cwd() : here });
} else {
  execFileSync("npx", args, { stdio: "inherit" });
}

const hash = createHash("sha256").update(readFileSync(html)).digest("hex");
writeFileSync(out + ".stamp", hash + "\n");
console.log(`hud.css rebuilt (index.html sha256 ${hash.slice(0, 12)}…)`);
