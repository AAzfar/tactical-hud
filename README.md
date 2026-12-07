# tactical-hud

MLBB draft and counter-item HUD. `index.html` is the page; `hud-data.js` holds all the game data
(patch label, hero roster, counter items). The Android app in [`android/`](android/README.md) bundles both.

## Updating for a new patch or season

Everything patch-specific is in `hud-data.js`. `index.html` has no patch numbers in it.

1. Increase `"dataVersion"` by 1. Installed HUDs ignore a download whose `dataVersion` isn't higher than theirs.
2. Set `"patch"` (e.g. `"2.2.24"`) and, for a new season, `"season"` (e.g. `"Season 43"`).
   Every label on the page (title, header tag, drawer, roster, sample-lineup button) follows.
3. Update `"sampleEnemyComp"` to five hero ids that fit the new meta.
4. Edit heroes and items: one hero per line, matched by `id`. A new hero needs
   `id`, `name`, `roles`, `lanes`, `tags`, `counters` and `reason`.
5. Keep the part after `window.HUD_DATA =` strict JSON: double quotes, no comments, no trailing commas.
6. Merge to `main`. That publishes the update (see below). New heroes also need their portraits
   learned in the app before auto-fill can recognise them.

### How updates reach installed HUDs

When the HUD opens (at most every 6 hours, or from **Check for data update** in the patch-data
drawer) it downloads `hud-data.js` from the `main` branch on raw.githubusercontent.com. The file is
parsed as JSON and validated, never run as code. If its `dataVersion` is higher, it is saved on the
device and used from then on. It applies straight away when the draft is empty, otherwise the next
time the HUD opens. When offline, the bundled or last downloaded copy is used.

So anything merged to `main` reaches every installed copy within hours, without an APK update.
Rebuild the APK only for code changes, or so that fresh installs start with the latest data.

On Android, importing hero icons by file name only knows the heroes bundled in the APK.

The page still loads from `file://` because the data is a `<script>` rather than a fetched `.json` file.
