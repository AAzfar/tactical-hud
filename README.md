# tactical-hud

MLBB draft and counter-item HUD. `index.html` is the page; `hud-data.js` holds all the game data
(patch label, hero roster, counter items). The Android app in [`android/`](android/README.md) bundles both.

## Updating for a new patch or season

Everything patch-specific is in `hud-data.js`. `index.html` has no patch numbers in it.

1. Set `"patch"` (e.g. `"2.2.24"`) and, for a new season, `"season"` (e.g. `"Season 43"`).
   Every label on the page (title, header tag, drawer, roster, sample-lineup button) follows.
2. Update `"sampleEnemyComp"` to five hero ids that fit the new meta.
3. Edit heroes and items: one hero per line, matched by `id`. A new hero needs
   `id`, `name`, `roles`, `lanes`, `tags`, `counters` and `reason`.
4. Keep the part after `window.HUD_DATA =` strict JSON: double quotes, no comments, no trailing commas.
5. For the Android app, rebuild the APK (see [android/README.md](android/README.md)). New heroes
   also need their portraits learned in the app before auto-fill can recognise them.

The page still loads from `file://` because the data is a `<script>` rather than a fetched `.json` file.
