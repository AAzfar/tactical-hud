// Mirrors the inline `tailwind.config` in ../../index.html so the APK can ship
// a pre-built stylesheet instead of loading the Tailwind CDN at runtime.
// The page is passed as raw content (not a glob) so this also works from UNC / WSL paths.
const fs = require("fs");
const path = require("path");

module.exports = {
  content: [{ raw: fs.readFileSync(path.join(__dirname, "../../index.html"), "utf8"), extension: "html" }],
  darkMode: "class",
  theme: {
    extend: {
      fontFamily: {
        sans: ["Inter", "sans-serif"],
        display: ["Rajdhani", "sans-serif"],
      },
      colors: {
        obsidian: "#090d16",
        hudcard: "#111827",
        hudborder: "#1f2937",
        gold: "#f59e0b",
        cyan: "#06b6d4",
      },
    },
  },
};
