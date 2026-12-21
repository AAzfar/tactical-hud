// Tactical HUD game data: patch label, hero roster and counter items.
// This is the file to edit for a balance patch or new season (see README.md).
//
// Everything after "window.HUD_DATA =" must stay strict JSON (double-quoted keys and strings,
// no comments, no trailing commas): the Android build and future tools parse it as JSON.
// It is a .js file rather than .json only so the page can load it from file:// with a <script> tag.
//
// "dataVersion" must go up by 1 on every change. Installed HUDs download this file from the main
// branch and only switch to it when its dataVersion is higher than the one they already have.
window.HUD_DATA = {
  "dataVersion": 3,
  "patch": "2.2.38",
  "season": "Season 43",
  "sampleEnemyComp": ["ruby", "hirara", "zhuxin", "obsidia", "marcel"],
  "heroes": [
    { "id": "belerick", "name": "Belerick", "roles": ["Tank"], "lanes": ["Roam", "EXP"], "tags": ["high_hp", "heavy_cc", "high_heal"], "counters": ["Karrie", "Lunox", "Valir", "X.Borg", "Diggie"], "reason": "Punishes fast-hitting marksmen with passive thorns; weak to %HP true damage & slow/kite mages." },
    { "id": "sun", "name": "Sun", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["attack_speed", "high_heal", "summons_clones"], "counters": ["Belerick", "X.Borg", "Terizla", "Ruby", "Odette"], "reason": "Clones trigger massive spell-vamp healing and Belerick thorn passive; AoE fighters melt dopplegangers." },
    { "id": "obsidia", "name": "Obsidia", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["crit_basic", "burst_phys", "high_mobility"], "counters": ["Belerick", "Lolita", "Hayabusa", "Saber", "Chou"], "reason": "High-tempo marksman (nerfed in 2.2.38); vulnerable to point-and-click dive assassins and thorn reflection." },
    { "id": "hirara", "name": "Hirara", "roles": ["Assassin", "Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["high_mobility", "burst_phys", "high_heal"], "counters": ["Khufra", "Minsitthar", "Franco", "Phoveus", "Saber"], "reason": "Dash-heavy S42 skirmisher; grounded completely by Minsitthar ult, Khufra ball, or suppress." },
    { "id": "marcel", "name": "Marcel", "roles": ["Support", "Tank"], "lanes": ["Roam"], "tags": ["shield_heavy", "heavy_cc", "high_heal"], "counters": ["Diggie", "Esmeralda", "Valentina", "Baxia", "Valir"], "reason": "S42 utility vanguard with heavy team shields/peel; countered by Esmeralda shield-steal & Diggie." },
    { "id": "masha", "name": "Masha", "roles": ["Fighter", "Tank"], "lanes": ["EXP", "Roam"], "tags": ["high_hp", "burst_phys", "attack_speed"], "counters": ["Karrie", "Valir", "X.Borg", "Melissa", "Lunox"], "reason": "Triple HP bar diver; 2.2.38 trades her chase and stun for 60% Feral attack speed. %HP shredders and slow/knockback deny her dive." },
    { "id": "irithel", "name": "Irithel", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["crit_basic", "burst_phys", "high_mobility"], "counters": ["Belerick", "Saber", "Brody", "Clint", "Hayabusa"], "reason": "Mobile AoE crit monster late-game; bully early with lane dominators or reflect crit damage." },
    { "id": "brody", "name": "Brody", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["burst_phys", "heavy_cc"], "counters": ["Lolita", "Hayabusa", "Lancelot", "Clint", "Natalia"], "reason": "Strong early-mid burst marksman; mobile untargetable assassins dodge his lock-on ult." },
    { "id": "eudora", "name": "Eudora", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Kagura", "Lancelot", "Chou", "Diggie", "Valentina"], "reason": "Single-target stun-burst; immune frames (Kagura/Lancelot) or Diggie ult neutralize her combo." },
    { "id": "bruno", "name": "Bruno", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["crit_basic", "burst_phys"], "counters": ["Belerick", "Brody", "Lolita", "Ling", "Lesley"], "reason": "Snowball crit marksman; Lolita shield blocks powerball and Belerick punishes crits." },
    { "id": "saber", "name": "Saber", "roles": ["Assassin"], "lanes": ["Jungle", "Roam"], "tags": ["burst_phys", "heavy_cc"], "counters": ["Argus", "Diggie", "Chou", "Benedetta", "Tigreal"], "reason": "Single-target lock-on burst; purify skills, immunity, or frontline tanks nullify his pick-off." },
    { "id": "karrie", "name": "Karrie", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "high_hp"], "counters": ["Lolita", "Clint", "Lesley", "Pharsa", "Hayabusa"], "reason": "Shreds tanks with true damage; out-ranged by artillery mages and long-range burst marksmen." },
    { "id": "lesley", "name": "Lesley", "roles": ["Marksman", "Assassin"], "lanes": ["Gold"], "tags": ["crit_basic", "burst_phys"], "counters": ["Clint", "Brody", "Hayabusa", "Natalia", "Rafaela"], "reason": "True-damage crit sniper; reveal skills break her camouflage and early burst denies scaling." },
    { "id": "xborg", "name": "X.Borg", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["high_heal", "high_hp"], "counters": ["Esmeralda", "Paquito", "Gloo", "Karrie", "Chou"], "reason": "Firaga armor sustain bruiser; burst fighters strip his armor quickly before he stacks heat." },
    { "id": "floryn", "name": "Floryn", "roles": ["Support"], "lanes": ["Roam"], "tags": ["high_heal", "shield_heavy"], "counters": ["Baxia", "Yin", "Natalia", "Atlas", "Franco"], "reason": "Global anti-heal-immune burst heal; dive assassins isolate and delete her before teamfights." },
    { "id": "zhuxin", "name": "Zhuxin", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Fanny", "Ling", "Helcurt", "Kagura", "Valentina"], "reason": "Continuous lantern displacement; hyper-mobile assassins escape her lantern tether easily." },
    { "id": "mathilda", "name": "Mathilda", "roles": ["Support", "Assassin"], "lanes": ["Roam", "Mid"], "tags": ["shield_heavy", "high_mobility"], "counters": ["Minsitthar", "Esmeralda", "Phoveus", "Khufra", "Franco"], "reason": "Enables free team dashes and shields; Minsitthar and Phoveus punish every Guiding Wind dash." },
    { "id": "fanny", "name": "Fanny", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Khufra", "Franco", "Saber", "Minsitthar", "Chou"], "reason": "Cable mobility terror; hard suppress and Khufra's Bouncing Ball stop her mid-flight." },
    { "id": "khufra", "name": "Khufra", "roles": ["Tank"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Diggie", "Valir", "Karrie", "Franco", "Valentina"], "reason": "Premier anti-dash engage tank; Diggie reverses his engage and Valir pushes him back." },
    { "id": "clint", "name": "Clint", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["burst_phys", "crit_basic"], "counters": ["Brody", "Lolita", "Hayabusa", "Irithel", "Lancelot"], "reason": "Strong lane bully with long passive range; vulnerable to dive assassins when dash is down." },
    { "id": "bane", "name": "Bane", "roles": ["Fighter", "Mage"], "lanes": ["Jungle", "EXP", "Mid"], "tags": ["high_heal", "burst_phys", "burst_magic"], "counters": ["Baxia", "Chou", "Lancelot", "Valir", "Lunox"], "reason": "Hybrid push & sustain threat; anti-heal cuts his rum healing and mobile fighters dodge sharks." },
    { "id": "chip", "name": "Chip", "roles": ["Support", "Tank"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_mobility", "high_hp"], "counters": ["Tigreal", "Atlas", "Odette", "Terizla", "Diggie"], "reason": "Global portal ganker; AoE wombo-combo heroes punish enemies teleporting through his portal." },
    { "id": "angela", "name": "Angela", "roles": ["Support"], "lanes": ["Roam"], "tags": ["shield_heavy", "high_heal"], "counters": ["Esmeralda", "Baxia", "Yin", "Saber", "Ling"], "reason": "Attaches massive shields to hypercarries; Esmeralda converts her shield into own HP." },
    { "id": "yve", "name": "Yve", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Ling", "Fanny", "Yu Zhong", "Chou", "Claude"], "reason": "Immobile zone control mage; backline divers flank her Real World Manipulation grid." },
    { "id": "tigreal", "name": "Tigreal", "roles": ["Tank"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Diggie", "Valir", "Akai", "Valentina", "Karrie"], "reason": "Devastating flicker-set tank; Diggie's Time Journey completely cancels his Sacred Hammer." },
    { "id": "franco", "name": "Franco", "roles": ["Tank"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Tigreal", "Atlas", "Diggie", "Wanwan", "Chou"], "reason": "Single-target hook & suppress; tanky engage setters punish him if he misses hooks." },
    { "id": "ling", "name": "Ling", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["high_mobility", "crit_basic", "burst_phys"], "counters": ["Khufra", "Minsitthar", "Saber", "Ruby", "Phoveus"], "reason": "Wall-hopping crit assassin; point-and-click CC or Minsitthar ult prevents Tempest of Blades." },
    { "id": "lancelot", "name": "Lancelot", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Khufra", "Minsitthar", "Phoveus", "Ruby", "Chou"], "reason": "Unlimited dashes through unmarked targets; 2.2.38 favours damage builds. Anti-dash lockdown stops his Puncture resets." },
    { "id": "hayabusa", "name": "Hayabusa", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Minsitthar", "Khufra", "Saber", "Sun", "Argus"], "reason": "Shadow-blinking burst assassin; Sun clones split his Shadow Kill damage and Minsitthar locks shadows." },
    { "id": "nolan", "name": "Nolan", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Khufra", "Phoveus", "Franco", "Saber", "Minsitthar"], "reason": "Low-cooldown rift burst; Phoveus gains free passive resets from every Nolan dash." },
    { "id": "suyou", "name": "Suyou", "roles": ["Assassin", "Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["burst_phys", "high_mobility", "high_heal"], "counters": ["Phoveus", "Khufra", "Ruby", "Valir", "Karrie"], "reason": "Tap/hold dual-form S42 meta jungler; heavy CC interrupts his hold-state damage reduction." },
    { "id": "joy", "name": "Joy", "roles": ["Assassin"], "lanes": ["Jungle", "EXP"], "tags": ["high_mobility", "sustained_magic"], "counters": ["Minsitthar", "Phoveus", "Esmeralda", "Franco", "Khufra"], "reason": "Beat-dashing magic diver; Minsitthar stops her dash beats and Esmeralda steals her shield." },
    { "id": "kagura", "name": "Kagura", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "high_mobility"], "counters": ["Lancelot", "Gusion", "Valentina", "Hayabusa", "Chou"], "reason": "Built-in purify umbrella mage; sustained mobility assassins chase her down after umbrella toss." },
    { "id": "valentina", "name": "Valentina", "roles": ["Mage"], "lanes": ["Mid", "EXP"], "tags": ["sustained_magic", "high_heal", "high_mobility"], "counters": ["Baxia", "Valir", "Lunox", "Pharsa", "Kagura"], "reason": "Steals game-changing ultimates & heals via passive; long-range artillery pokes her out." },
    { "id": "lunox", "name": "Lunox", "roles": ["Mage"], "lanes": ["Mid", "Jungle", "Gold"], "tags": ["sustained_magic", "burst_magic", "high_hp"], "counters": ["Lolita", "Chou", "Hayabusa", "Kagura", "Franco"], "reason": "Melts tanks with Chaos Assault; Lolita blocks her dark orbs and assassins bait Brilliance." },
    { "id": "beatrix", "name": "Beatrix", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["burst_phys", "attack_speed"], "counters": ["Lolita", "Natalia", "Hayabusa", "Clint", "Chou"], "reason": "Four-weapon tactical marksman; Lolita shield blocks Renner/Bennett and divers close the gap." },
    { "id": "claude", "name": "Claude", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "high_mobility"], "counters": ["Belerick", "Lesley", "Clint", "Franco", "Kaja"], "reason": "Blazing Duet AoE teamfighter; Belerick thorns shred him during ult and suppress cancels it." },
    { "id": "wanwan", "name": "Wanwan", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "high_mobility"], "counters": ["Phoveus", "Khufra", "Minsitthar", "Franco", "Brody"], "reason": "Every basic attack triggers a hop, fueling Phoveus passive and Khufra knockups." },
    { "id": "melissa", "name": "Melissa", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "crit_basic"], "counters": ["Belerick", "Clint", "Pharsa", "Xavier", "Claude"], "reason": "Cuddles ult blocks melee divers; long-range mages and Belerick passive bypass her barrier." },
    { "id": "moskov", "name": "Moskov", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "crit_basic", "heavy_cc"], "counters": ["Belerick", "Lolita", "Clint", "Natalia", "Chou"], "reason": "High attack-speed spear stunner; Belerick & Blade Armor punish his rapid basic attacks." },
    { "id": "estes", "name": "Estes", "roles": ["Support"], "lanes": ["Roam"], "tags": ["high_heal"], "counters": ["Baxia", "Atlas", "Tigreal", "Carmilla", "Luo Yi"], "reason": "Forces enemies to group tightly for heals, setting up massive AoE wombo-combos." },
    { "id": "diggie", "name": "Diggie", "roles": ["Support"], "lanes": ["Roam"], "tags": ["shield_heavy", "sustained_magic"], "counters": ["Hilda", "Natalia", "Chou", "Esmeralda", "Saber"], "reason": "Anti-CC ultimate; aggressive early invaders bully him in egg/owl form." },
    { "id": "chou", "name": "Chou", "roles": ["Fighter"], "lanes": ["EXP", "Roam"], "tags": ["heavy_cc", "high_mobility", "burst_phys"], "counters": ["Phoveus", "Minsitthar", "Ruby", "Yu Zhong", "Paquito"], "reason": "Multi-dash kick playmaker; anti-dash fighters and sustained bruisers out-trade him." },
    { "id": "yuzhong", "name": "Yu Zhong", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["high_heal", "high_hp", "heavy_cc"], "counters": ["Baxia", "Karrie", "Valir", "Dyrroth", "X.Borg"], "reason": "Sha Residue sustain dive bruiser; anti-heal and %HP shred stop his frontline raid-boss mode." },
    { "id": "terizla", "name": "Terizla", "roles": ["Fighter", "Tank"], "lanes": ["EXP"], "tags": ["high_hp", "heavy_cc", "high_heal"], "counters": ["Valir", "Karrie", "X.Borg", "Lunox", "Dyrroth"], "reason": "Slow heavy-hitting hammer bruiser; easily kited by Valir or shredded by true damage." },
    { "id": "arlott", "name": "Arlott", "roles": ["Fighter", "Assassin"], "lanes": ["EXP", "Roam"], "tags": ["high_mobility", "heavy_cc", "high_heal"], "counters": ["Minsitthar", "Phoveus", "Khufra", "Ruby", "Diggie"], "reason": "Resets Vengeance dashes on CC'd targets; Minsitthar and Phoveus shut down dash chains." },
    { "id": "ruby", "name": "Ruby", "roles": ["Fighter", "Tank"], "lanes": ["EXP", "Roam"], "tags": ["high_heal", "heavy_cc"], "counters": ["Baxia", "Phoveus", "Valir", "Karrie", "Dyrroth"], "reason": "Spell-vamp CC machine; anti-heal cuts her sustain while Phoveus punishes her passive hops." },
    { "id": "fredrinn", "name": "Fredrinn", "roles": ["Tank", "Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["high_hp", "heavy_cc", "high_heal"], "counters": ["Karrie", "Valir", "Lunox", "X.Borg", "Diggie"], "reason": "Crystal energy gray-HP tank; true damage ignores his defenses and Valir kites his taunt." },
    { "id": "phoveus", "name": "Phoveus", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["high_hp", "shield_heavy", "sustained_magic"], "counters": ["Esmeralda", "Karrie", "Valir", "X.Borg", "Lunox"], "reason": "Punishes dashes with slams & shields; Esmeralda steals his shield and immobile shredders melt him." },
    { "id": "minsitthar", "name": "Minsitthar", "roles": ["Fighter"], "lanes": ["EXP", "Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Valir", "Diggie", "Karrie", "Lunox", "X.Borg"], "reason": "King's Calling disables all blink/dash skills; immobile DPS and Valir knockback counter him." },
    { "id": "esmeralda", "name": "Esmeralda", "roles": ["Tank", "Mage"], "lanes": ["EXP", "Mid"], "tags": ["shield_heavy", "high_heal", "high_mobility"], "counters": ["Baxia", "Dyrroth", "Karrie", "Thamuz", "Valir"], "reason": "Ignores and absorbs enemy shields; armor shredders (Dyroth) and anti-heal cut her down." },
    { "id": "baxia", "name": "Baxia", "roles": ["Tank"], "lanes": ["Jungle", "Roam"], "tags": ["high_hp", "heavy_cc"], "counters": ["Karrie", "Lunox", "Valir", "Diggie", "X.Borg"], "reason": "Built-in 50% anti-heal passive tank; vulnerable to true damage and slow kiting." },
    { "id": "valir", "name": "Valir", "roles": ["Mage"], "lanes": ["Mid", "Roam"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Fanny", "Ling", "Hayabusa", "Lancelot", "Kagura"], "reason": "Ultimate anti-dive slow/knockback mage; high-mobility assassins bypass his Searing Torrent." },
    { "id": "lolita", "name": "Lolita", "roles": ["Support", "Tank"], "lanes": ["Roam"], "tags": ["shield_heavy", "heavy_cc"], "counters": ["Chou", "Atlas", "Tigreal", "Valir", "Yin"], "reason": "Reflects all ranged projectiles; melee CC displacement interrupts her Guardian's Bulwark." },
    { "id": "sora", "name": "Sora", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Khufra", "Minsitthar", "Phoveus", "Ruby", "Valir"], "reason": "Fluid combo-chaining skirmisher; anti-dash lockdown and sustained CC break his rhythm." },
    { "id": "zetian", "name": "Zetian", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "burst_magic", "heavy_cc"], "counters": ["Lancelot", "Ling", "Fanny", "Gusion", "Hayabusa"], "reason": "Long-range zone mage; mobile assassins collapse on her once her control skills are spent." },
    { "id": "kalea", "name": "Kalea", "roles": ["Support", "Fighter"], "lanes": ["Roam"], "tags": ["high_heal", "heavy_cc", "high_hp"], "counters": ["Baxia", "Valir", "Karrie", "Esmeralda", "Diggie"], "reason": "Sustain-heavy brawling roamer; anti-heal and kiting mages deny her extended trades." },
    { "id": "lukas", "name": "Lukas", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["high_hp", "high_heal", "heavy_cc"], "counters": ["Baxia", "Karrie", "Valir", "Dyrroth", "X.Borg"], "reason": "Transforming sustain bruiser; anti-heal and %HP shred cut through his beast form." },
    { "id": "cici", "name": "Cici", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["high_mobility", "high_heal", "attack_speed"], "counters": ["Minsitthar", "Phoveus", "Khufra", "Baxia", "Ruby"], "reason": "Yo-yo bouncing lifesteal fighter; anti-dash and anti-heal stop her slippery sustain." },
    { "id": "ixia", "name": "Ixia", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "high_heal"], "counters": ["Hayabusa", "Lancelot", "Saber", "Natalia", "Gusion"], "reason": "Immobile lifesteal ray marksman; divers reach her before Star Lance stacks build." },
    { "id": "novaria", "name": "Novaria", "roles": ["Mage"], "lanes": ["Mid", "Roam"], "tags": ["burst_magic"], "counters": ["Lancelot", "Fanny", "Hayabusa", "Ling", "Saber"], "reason": "Wall-piercing sniper mage; assassins who close the gap delete her low HP pool." },
    { "id": "julian", "name": "Julian", "roles": ["Fighter", "Mage"], "lanes": ["Jungle", "EXP"], "tags": ["burst_magic", "heavy_cc", "high_mobility"], "counters": ["Minsitthar", "Phoveus", "Khufra", "Diggie", "Esmeralda"], "reason": "Combo-enhancing hybrid diver; Phoveus and Minsitthar punish his scythe/sword dashes." },
    { "id": "edith", "name": "Edith", "roles": ["Tank", "Marksman"], "lanes": ["Roam", "EXP"], "tags": ["heavy_cc", "high_hp", "attack_speed"], "counters": ["Karrie", "Valir", "Diggie", "X.Borg", "Lunox"], "reason": "Phylax tank turns into a Wrath marksman (magic-scaling attacks since 2.2.38); true damage and kiting outlast both forms." },
    { "id": "yin", "name": "Yin", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["burst_phys", "heavy_cc"], "counters": ["Diggie", "Kagura", "Lolita", "Melissa", "Chou"], "reason": "Isolates a target in Lie's domain; Diggie purify and immunity frames waste his ult." },
    { "id": "xavier", "name": "Xavier", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "sustained_magic"], "counters": ["Lancelot", "Gusion", "Hayabusa", "Ling", "Fanny"], "reason": "Long-range multi-hit laser mage; assassins exploit his slow transcendence ramp." },
    { "id": "aamon", "name": "Aamon", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["burst_magic", "high_mobility"], "counters": ["Saber", "Khufra", "Franco", "Kaja", "Phoveus"], "reason": "Invisible shard-burst assassin; point-and-click lockdown catches him out of stealth." },
    { "id": "aulus", "name": "Aulus", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["attack_speed", "high_hp"], "counters": ["Valir", "Karrie", "Belerick", "Esmeralda", "Franco"], "reason": "Late-game axe scaler; kite him early and punish his basic-attack reliance with thorns." },
    { "id": "natan", "name": "Natan", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["sustained_magic", "attack_speed"], "counters": ["Hayabusa", "Lancelot", "Saber", "Natalia", "Kaja"], "reason": "Magic marksman with entanglement clones; divers burst him before he scales." },
    { "id": "gloo", "name": "Gloo", "roles": ["Tank"], "lanes": ["Roam", "EXP"], "tags": ["high_hp", "heavy_cc", "high_heal"], "counters": ["Karrie", "Valir", "Lunox", "X.Borg", "Dyrroth"], "reason": "Splits and latches onto carries; true damage and %HP shred melt his body pieces." },
    { "id": "paquito", "name": "Paquito", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["burst_phys", "heavy_cc", "high_mobility"], "counters": ["Phoveus", "Minsitthar", "Ruby", "Yu Zhong", "Esmeralda"], "reason": "Champ Stance burst brawler; sustained fighters out-trade his short combo windows." },
    { "id": "barats", "name": "Barats", "roles": ["Tank", "Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["high_hp", "heavy_cc"], "counters": ["Karrie", "Valir", "Lunox", "X.Borg", "Dyrroth"], "reason": "Stacking giant tank; true damage and slows punish his reliance on Detona's growth." },
    { "id": "khaleed", "name": "Khaleed", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["high_heal", "heavy_cc", "high_mobility"], "counters": ["Baxia", "Valir", "Esmeralda", "Dyrroth", "Minsitthar"], "reason": "Sand-surfing sustain fighter; anti-heal and slows stop his Desert Tornado engages." },
    { "id": "benedetta", "name": "Benedetta", "roles": ["Assassin", "Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["high_mobility", "burst_phys"], "counters": ["Minsitthar", "Khufra", "Phoveus", "Saber", "Franco"], "reason": "Dash-and-dodge duelist; anti-dash and point-and-click CC deny her Elapsed Daytime." },
    { "id": "luoyi", "name": "Luo Yi", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Lancelot", "Ling", "Fanny", "Hayabusa", "Kagura"], "reason": "Yin-yang teleport combo mage; mobile assassins collapse before she connects marks." },
    { "id": "popolkupa", "name": "Popol and Kupa", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["heavy_cc", "summons_clones"], "counters": ["Hayabusa", "Lancelot", "Claude", "Saber", "Odette"], "reason": "Trap-and-wolf duo; AoE damage kills Kupa and divers catch Popol alone." },
    { "id": "atlas", "name": "Atlas", "roles": ["Tank"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Diggie", "Valir", "Karrie", "Kaja", "Valentina"], "reason": "Massive AoE pull initiator; Diggie ult and knockbacks dismantle Fatal Links." },
    { "id": "carmilla", "name": "Carmilla", "roles": ["Support"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp"], "counters": ["Diggie", "Valir", "Lolita", "Karrie", "Kagura"], "reason": "Chain-link CC roamer; purify and spread positioning break Curse of Blood." },
    { "id": "cecilion", "name": "Cecilion", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "sustained_magic"], "counters": ["Lancelot", "Gusion", "Saber", "Hayabusa", "Natalia"], "reason": "Mana-scaling artillery mage; early dive pressure denies his stacks." },
    { "id": "silvanna", "name": "Silvanna", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["heavy_cc", "burst_magic", "high_heal"], "counters": ["Diggie", "Valir", "Baxia", "Karrie", "Esmeralda"], "reason": "Imperial Justice cage duelist; purify and anti-heal blunt her trap-and-burst." },
    { "id": "dyrroth", "name": "Dyrroth", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["burst_phys", "high_heal"], "counters": ["Phoveus", "Esmeralda", "Ruby", "Yu Zhong", "Belerick"], "reason": "Early armor-shred burst fighter; sustained bruisers out-last his combo window." },
    { "id": "lylia", "name": "Lylia", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "high_mobility"], "counters": ["Hayabusa", "Lancelot", "Saber", "Natalia", "Fanny"], "reason": "Shadow-bomb poke mage with rewind ult; burst her before Black Shoes resets HP." },
    { "id": "guinevere", "name": "Guinevere", "roles": ["Fighter", "Mage"], "lanes": ["EXP", "Jungle"], "tags": ["burst_magic", "heavy_cc", "high_mobility"], "counters": ["Diggie", "Minsitthar", "Khufra", "Valir", "Kaja"], "reason": "Airborne-combo burst fighter; Diggie and Minsitthar stop her Violet Requiem dive." },
    { "id": "granger", "name": "Granger", "roles": ["Marksman"], "lanes": ["Gold", "Jungle"], "tags": ["burst_phys", "high_mobility"], "counters": ["Lolita", "Belerick", "Saber", "Natalia", "Hayabusa"], "reason": "Six-bullet burst carry; Lolita shield eats his Death Sonata and divers punish dashes." },
    { "id": "badang", "name": "Badang", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["burst_phys", "heavy_cc"], "counters": ["Diggie", "Valir", "Kagura", "Lancelot", "Chou"], "reason": "Wall-trap burst fighter; purify and dash escapes break Fist Crack combos." },
    { "id": "faramis", "name": "Faramis", "roles": ["Support", "Mage"], "lanes": ["Roam", "Mid"], "tags": ["sustained_magic", "high_heal"], "counters": ["Baxia", "Natalia", "Saber", "Lancelot", "Helcurt"], "reason": "Revive-enabling teamfight support; burst picks before Cult Altar gets value." },
    { "id": "kadita", "name": "Kadita", "roles": ["Mage", "Assassin"], "lanes": ["Mid", "Roam"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Kagura", "Diggie", "Chou", "Saber", "Franco"], "reason": "Untargetable wave-burst mage; lockdown her once Ocean's Fury ends." },
    { "id": "harith", "name": "Harith", "roles": ["Mage"], "lanes": ["Gold", "Mid"], "tags": ["sustained_magic", "high_mobility", "shield_heavy"], "counters": ["Minsitthar", "Khufra", "Phoveus", "Esmeralda", "Saber"], "reason": "Dash-resetting magic carry; anti-dash heroes ground him in Chrono Dash." },
    { "id": "thamuz", "name": "Thamuz", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["high_heal", "attack_speed", "high_hp"], "counters": ["Baxia", "Valir", "Karrie", "Esmeralda", "Lunox"], "reason": "Lava-scythe sustain diver; anti-heal and kiting deny his Chaos Assault rampage." },
    { "id": "kimmy", "name": "Kimmy", "roles": ["Marksman", "Mage"], "lanes": ["Gold", "Mid"], "tags": ["sustained_magic", "attack_speed"], "counters": ["Hayabusa", "Lancelot", "Natalia", "Saber", "Gusion"], "reason": "Mobile hybrid spray carry; burst assassins catch her while she channels." },
    { "id": "hanzo", "name": "Hanzo", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["burst_phys", "high_heal"], "counters": ["Saber", "Franco", "Natalia", "Kaja", "Helcurt"], "reason": "Leaves his body vulnerable while in Kinjutsu form; hunt the stationary body." },
    { "id": "leomord", "name": "Leomord", "roles": ["Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["burst_phys", "high_mobility", "high_hp"], "counters": ["Minsitthar", "Khufra", "Phoveus", "Valir", "Franco"], "reason": "Barbiel-mounted dive fighter; anti-dash and knockups stop his mounted charge." },
    { "id": "vale", "name": "Vale", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Lancelot", "Kagura", "Gusion", "Hayabusa", "Chou"], "reason": "AoE windblade burst mage; mobile heroes dodge Windstorm and dive him." },
    { "id": "aldous", "name": "Aldous", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["burst_phys", "high_hp", "shield_heavy"], "counters": ["Lolita", "Diggie", "Chou", "Franco", "Valir"], "reason": "Stacked one-punch global diver; Lolita shield and displacement waste Contract: Chase Fate." },
    { "id": "selena", "name": "Selena", "roles": ["Assassin", "Mage"], "lanes": ["Roam", "Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Kagura", "Diggie", "Chou", "Saber", "Lancelot"], "reason": "Long-range arrow stunner; dodge Soul Eater and dive her in Elven form." },
    { "id": "kaja", "name": "Kaja", "roles": ["Support", "Fighter"], "lanes": ["Roam"], "tags": ["heavy_cc", "burst_magic"], "counters": ["Diggie", "Valir", "Lolita", "Chou", "Esmeralda"], "reason": "Suppress-and-drag catcher; Diggie ult frees the target from Divine Judgment." },
    { "id": "change", "name": "Chang'e", "roles": ["Mage"], "lanes": ["Mid", "Gold"], "tags": ["sustained_magic", "shield_heavy"], "counters": ["Lancelot", "Hayabusa", "Natalia", "Saber", "Helcurt"], "reason": "Shielded crescent spam mage; divers punish her short range during Meteor Shower." },
    { "id": "hanabi", "name": "Hanabi", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "shield_heavy", "crit_basic"], "counters": ["Esmeralda", "Saber", "Natalia", "Lancelot", "Hayabusa"], "reason": "CC-immune shield carry; Esmeralda absorbs her Ninjutsu shield and assassins burst through it." },
    { "id": "uranus", "name": "Uranus", "roles": ["Tank"], "lanes": ["EXP"], "tags": ["high_heal", "high_hp"], "counters": ["Baxia", "Karrie", "Dyrroth", "X.Borg", "Valir"], "reason": "Regeneration lane tank; anti-heal and true damage break his endless sustain." },
    { "id": "martis", "name": "Martis", "roles": ["Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["burst_phys", "heavy_cc", "high_mobility"], "counters": ["Phoveus", "Minsitthar", "Khufra", "Ruby", "Diggie"], "reason": "Execute-reset Mortal Coil fighter; anti-dash grounds his Ashura chain." },
    { "id": "gusion", "name": "Gusion", "roles": ["Assassin"], "lanes": ["Jungle", "Mid"], "tags": ["burst_magic", "high_mobility"], "counters": ["Khufra", "Minsitthar", "Saber", "Kaja", "Franco"], "reason": "Dagger-blink burst assassin; Khufra and Minsitthar stop Incandescence resets." },
    { "id": "jawhead", "name": "Jawhead", "roles": ["Fighter"], "lanes": ["Roam", "EXP"], "tags": ["heavy_cc", "burst_phys"], "counters": ["Diggie", "Valir", "Kagura", "Lolita", "Chou"], "reason": "Throw-and-lock pick fighter; Diggie and Kagura purify Ejector catches." },
    { "id": "pharsa", "name": "Pharsa", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "sustained_magic"], "counters": ["Lancelot", "Hayabusa", "Helcurt", "Fanny", "Natalia"], "reason": "Feathered Air Strike artillery mage; assassins catch her rooted in flight." },
    { "id": "helcurt", "name": "Helcurt", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["burst_phys", "heavy_cc", "high_mobility"], "counters": ["Saber", "Franco", "Khufra", "Kaja", "Ruby"], "reason": "Darkness-ult silencing assassin; tanky peel survives his single-target burst." },
    { "id": "zhask", "name": "Zhask", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "summons_clones"], "counters": ["Lancelot", "Hayabusa", "Saber", "Fanny", "Natalia"], "reason": "Spawn-based tower pusher; dive the body while the spawn is away." },
    { "id": "hylos", "name": "Hylos", "roles": ["Tank"], "lanes": ["Roam", "Jungle"], "tags": ["high_hp", "heavy_cc"], "counters": ["Karrie", "Valir", "Lunox", "X.Borg", "Dyrroth"], "reason": "Massive HP chase tank; true damage and %HP shred ignore his bulk." },
    { "id": "odette", "name": "Odette", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Franco", "Kaja", "Saber", "Chou", "Diggie"], "reason": "Channeling Swan Song AoE; any interrupt or suppress cancels her ult." },
    { "id": "argus", "name": "Argus", "roles": ["Fighter"], "lanes": ["EXP", "Jungle"], "tags": ["burst_phys", "attack_speed"], "counters": ["Franco", "Kaja", "Minsitthar", "Valir", "Belerick"], "reason": "Undying-ult split pusher; CC him through Eternal Evil and kite until it ends." },
    { "id": "grock", "name": "Grock", "roles": ["Tank"], "lanes": ["Roam", "EXP"], "tags": ["high_hp", "heavy_cc"], "counters": ["Karrie", "Valir", "Lunox", "Diggie", "Dyrroth"], "reason": "Wall-building engage tank; true damage and knockbacks counter Wild Charge." },
    { "id": "harley", "name": "Harley", "roles": ["Assassin", "Mage"], "lanes": ["Jungle", "Mid"], "tags": ["burst_magic", "high_mobility"], "counters": ["Saber", "Kaja", "Franco", "Khufra", "Diggie"], "reason": "Fire-circle burst mage; point-and-click CC catches him once Escaping Trick is used." },
    { "id": "gatotkaca", "name": "Gatotkaca", "roles": ["Tank", "Fighter"], "lanes": ["Roam", "EXP"], "tags": ["heavy_cc", "high_hp", "burst_magic"], "counters": ["Diggie", "Valir", "Karrie", "Lunox", "Valentina"], "reason": "Taunt-landing initiator; Diggie ult and kiting mages neutralize Avatar of Guardian." },
    { "id": "roger", "name": "Roger", "roles": ["Fighter", "Marksman"], "lanes": ["Jungle", "Gold"], "tags": ["burst_phys", "high_mobility"], "counters": ["Saber", "Franco", "Kaja", "Phoveus", "Khufra"], "reason": "Wolf-form executioner jungler; lockdown before he transforms and leaps." },
    { "id": "vexana", "name": "Vexana", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Lancelot", "Hayabusa", "Gusion", "Fanny", "Ling"], "reason": "Immobile curse mage; any gap-closer threatens her before Eternal Guard spawns." },
    { "id": "lapulapu", "name": "Lapu-Lapu", "roles": ["Fighter"], "lanes": ["EXP"], "tags": ["burst_phys", "high_heal", "heavy_cc"], "counters": ["Baxia", "Valir", "Esmeralda", "Phoveus", "Ruby"], "reason": "Twin-blade stance fighter; anti-heal and slows punish Bravest Fighter sustain." },
    { "id": "aurora", "name": "Aurora", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Lancelot", "Hayabusa", "Fanny", "Gusion", "Kagura"], "reason": "Frozen AoE burst mage; she is slow and immobile against divers." },
    { "id": "hilda", "name": "Hilda", "roles": ["Fighter", "Tank"], "lanes": ["Roam", "EXP"], "tags": ["high_hp", "high_heal", "burst_phys"], "counters": ["Baxia", "Karrie", "Valir", "Dyrroth", "Esmeralda"], "reason": "Bush-ambush early bully; anti-heal and true damage blunt her regen." },
    { "id": "cyclops", "name": "Cyclops", "roles": ["Mage"], "lanes": ["Mid", "Jungle"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Kagura", "Diggie", "Lancelot", "Saber", "Natalia"], "reason": "Point-and-click immobilize ult; purify or CC him before Planet Trap lands." },
    { "id": "johnson", "name": "Johnson", "roles": ["Tank", "Support"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_hp", "shield_heavy"], "counters": ["Diggie", "Valir", "Karrie", "Lunox", "Kaja"], "reason": "Car-crash global engage; Diggie ult and knockbacks stop Fast Delivery." },
    { "id": "yisunshin", "name": "Yi Sun-shin", "roles": ["Assassin", "Marksman"], "lanes": ["Jungle", "Gold"], "tags": ["burst_phys", "crit_basic"], "counters": ["Saber", "Franco", "Kaja", "Natalia", "Lolita"], "reason": "Hybrid ranged/melee jungler; dive his backline before Turtle Ship barrages." },
    { "id": "alpha", "name": "Alpha", "roles": ["Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["high_heal", "burst_phys"], "counters": ["Baxia", "Valir", "Esmeralda", "Phoveus", "Ruby"], "reason": "Beta-strike sustain fighter; anti-heal and slows counter his Spear of Alpha." },
    { "id": "freya", "name": "Freya", "roles": ["Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["shield_heavy", "attack_speed", "high_mobility"], "counters": ["Esmeralda", "Minsitthar", "Valir", "Belerick", "Khufra"], "reason": "Sacred-orb jumping fighter; Esmeralda steals her shields and anti-dash grounds her." },
    { "id": "natalia", "name": "Natalia", "roles": ["Assassin"], "lanes": ["Roam", "Jungle"], "tags": ["burst_phys", "high_mobility"], "counters": ["Saber", "Kaja", "Franco", "Lolita", "Khufra"], "reason": "Stealth back-line burster; reveal on hit and point-and-click CC catch her." },
    { "id": "gord", "name": "Gord", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["sustained_magic", "heavy_cc"], "counters": ["Lancelot", "Hayabusa", "Fanny", "Saber", "Natalia"], "reason": "Channel laser mage with no escape; dive him while Mystic Gush channels." },
    { "id": "minotaur", "name": "Minotaur", "roles": ["Tank", "Support"], "lanes": ["Roam"], "tags": ["heavy_cc", "high_heal", "high_hp"], "counters": ["Diggie", "Valir", "Karrie", "Lunox", "Baxia"], "reason": "Rage-mode AoE knockup tank; Diggie ult and kiting mages dodge Minoan Fury." },
    { "id": "layla", "name": "Layla", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["burst_phys", "crit_basic"], "counters": ["Saber", "Hayabusa", "Lancelot", "Natalia", "Kaja"], "reason": "No escapes, all range; any assassin with lockdown deletes her." },
    { "id": "zilong", "name": "Zilong", "roles": ["Fighter", "Assassin"], "lanes": ["EXP", "Jungle"], "tags": ["attack_speed", "high_mobility", "burst_phys"], "counters": ["Franco", "Kaja", "Saber", "Khufra", "Belerick"], "reason": "Spear-flip split pusher; point-and-click CC stops Supreme Warrior escapes." },
    { "id": "rafaela", "name": "Rafaela", "roles": ["Support"], "lanes": ["Roam"], "tags": ["high_heal"], "counters": ["Baxia", "Natalia", "Saber", "Helcurt", "Franco"], "reason": "Heal-and-speed support; anti-heal and burst pick-offs remove her impact." },
    { "id": "akai", "name": "Akai", "roles": ["Tank"], "lanes": ["Roam", "Jungle"], "tags": ["heavy_cc", "high_hp", "shield_heavy"], "counters": ["Diggie", "Valir", "Karrie", "Lunox", "Kaja"], "reason": "Hurricane Dance wall-pinning tank; Diggie ult frees teammates from Akai's spin." },
    { "id": "karina", "name": "Karina", "roles": ["Assassin"], "lanes": ["Jungle"], "tags": ["burst_magic", "high_mobility"], "counters": ["Saber", "Kaja", "Franco", "Khufra", "Diggie"], "reason": "Kill-reset Corpse Strike mage assassin; lock her before resets snowball." },
    { "id": "alucard", "name": "Alucard", "roles": ["Fighter", "Assassin"], "lanes": ["Jungle", "EXP"], "tags": ["high_heal", "burst_phys"], "counters": ["Baxia", "Valir", "Esmeralda", "Saber", "Ruby"], "reason": "Lifesteal Fission Wave dive; anti-heal and CC chains keep him from sustaining." },
    { "id": "nana", "name": "Nana", "roles": ["Mage", "Support"], "lanes": ["Mid", "Roam"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Kagura", "Lancelot", "Diggie", "Fanny", "Hayabusa"], "reason": "Molina transform poke mage; dodge Molina Smash and dive past Molina's passive." },
    { "id": "alice", "name": "Alice", "roles": ["Mage", "Tank"], "lanes": ["Mid", "EXP", "Roam"], "tags": ["high_heal", "sustained_magic", "high_mobility"], "counters": ["Baxia", "Valir", "Esmeralda", "Saber", "Franco"], "reason": "Blood Ode drain diver; anti-heal and CC interrupt her lifesteal ult." },
    { "id": "balmond", "name": "Balmond", "roles": ["Fighter"], "lanes": ["Jungle", "EXP"], "tags": ["high_heal", "high_hp"], "counters": ["Baxia", "Valir", "Karrie", "Esmeralda", "X.Borg"], "reason": "Cyclone Sweep sustain jungler; anti-heal and kiting punish his melee spin." },
    { "id": "miya", "name": "Miya", "roles": ["Marksman"], "lanes": ["Gold"], "tags": ["attack_speed", "crit_basic"], "counters": ["Saber", "Hayabusa", "Lancelot", "Natalia", "Belerick"], "reason": "Attack-speed hypercarry; burst her before Moon Blessing stacks and punish with thorns." },
    { "id": "dori", "name": "Dori", "roles": ["Mage"], "lanes": ["Mid"], "tags": ["burst_magic", "heavy_cc"], "counters": ["Lancelot", "Hayabusa", "Fanny", "Ling", "Gusion"], "reason": "S43 ring-zone mage with no ultimate; mark-detonate poke and Starlit Parade stun, but dash assassins slip her rings and dive her." }
  ],
  "items": [
    {
      "id": "dominance_ice",
      "name": "Dominance Ice",
      "category": "Defense • Anti-Heal & Atk Spd",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser"
      ],
      "patchNote": "40 Phys & 40 Mag Def + scaling hybrid defense; reduces enemy Shield & HP Regen by 60% and lowers Attack Speed.",
      "triggerTags": [
        "high_heal",
        "shield_heavy",
        "attack_speed"
      ],
      "priorityBase": 95,
      "accent": "cyan"
    },
    {
      "id": "sea_halberd",
      "name": "Sea Halberd",
      "category": "Attack • Anti-Heal & Tank Shred",
      "forRoles": [
        "Physical DPS",
        "Fighter/Bruiser"
      ],
      "patchNote": "Reduces enemy Shield & HP Regen by 60% for 3s; deals +8% bonus damage against targets with higher extra HP.",
      "triggerTags": [
        "high_heal",
        "shield_heavy",
        "high_hp"
      ],
      "priorityBase": 92,
      "accent": "amber"
    },
    {
      "id": "glowing_wand",
      "name": "Glowing Wand",
      "category": "Magic • Anti-Heal & HP Burn",
      "forRoles": [
        "Magic DPS"
      ],
      "patchNote": "Applies Lifebane (cuts enemy Shield & HP Regen by 50%) plus %Max HP magic burn—essential for Mages vs sustain.",
      "triggerTags": [
        "high_heal",
        "shield_heavy",
        "high_hp"
      ],
      "priorityBase": 92,
      "accent": "purple"
    },
    {
      "id": "blade_armor",
      "name": "Blade Armor",
      "category": "Defense • Anti-Crit & Reflect",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser"
      ],
      "patchNote": "80 Phys Def + 20% Crit Damage Reduction; reflects basic attack damage back at crit/attack-speed carries.",
      "triggerTags": [
        "crit_basic",
        "attack_speed",
        "summons_clones"
      ],
      "priorityBase": 90,
      "accent": "amber"
    },
    {
      "id": "antique_cuirass",
      "name": "Antique Cuirass",
      "category": "Defense • Anti-Skill Phys Burst",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser"
      ],
      "patchNote": "Reduces attacker's Physical Attack by 6% per stack (up to 3 stacks) when hit by physical skills.",
      "triggerTags": [
        "burst_phys"
      ],
      "priorityBase": 88,
      "accent": "rose"
    },
    {
      "id": "wind_of_nature",
      "name": "Wind of Nature",
      "category": "Attack • 2s Physical Immunity",
      "forRoles": [
        "Physical DPS"
      ],
      "patchNote": "Active 'Wind Chant': Grants 2s immunity to all Physical Damage (1s for non-Marksmen). Pop during assassin dive!",
      "triggerTags": [
        "burst_phys",
        "crit_basic"
      ],
      "priorityBase": 91,
      "accent": "amber"
    },
    {
      "id": "athena_shield",
      "name": "Athena's Shield",
      "category": "Defense • Anti-Magic Burst",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser",
        "Physical DPS"
      ],
      "patchNote": "Reduces Magic Damage taken by 25% for 3s upon taking magic damage—mandatory vs one-shot burst mages.",
      "triggerTags": [
        "burst_magic"
      ],
      "priorityBase": 90,
      "accent": "purple"
    },
    {
      "id": "radiant_armor",
      "name": "Radiant Armor",
      "category": "Defense • Anti-Sustained Magic",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser"
      ],
      "patchNote": "Grants stacking Magic Defense on each magic hit—counters multi-tick DPS mages (Zhuxin, Yve, Lunox, Valir).",
      "triggerTags": [
        "sustained_magic"
      ],
      "priorityBase": 89,
      "accent": "violet"
    },
    {
      "id": "rose_gold_meteor",
      "name": "Rose Gold Meteor",
      "category": "Attack • Anti-Magic Lifeline",
      "forRoles": [
        "Physical DPS",
        "Fighter/Bruiser"
      ],
      "patchNote": "Triggers a thick Lifeline shield + Magic Def & movement speed when HP drops below 30%.",
      "triggerTags": [
        "burst_magic",
        "sustained_magic"
      ],
      "priorityBase": 85,
      "accent": "cyan"
    },
    {
      "id": "demon_hunter_sword",
      "name": "Demon Hunter Sword",
      "category": "Attack • %HP Tank Shredder",
      "forRoles": [
        "Physical DPS",
        "Fighter/Bruiser"
      ],
      "patchNote": "Basic attacks deal 8% of target's current HP as bonus physical damage—melts Belerick, Fredrinn & Masha.",
      "triggerTags": [
        "high_hp"
      ],
      "priorityBase": 88,
      "accent": "lime"
    },
    {
      "id": "wishing_lantern",
      "name": "Wishing Lantern",
      "category": "Magic • %HP Tank Shredder",
      "forRoles": [
        "Magic DPS"
      ],
      "patchNote": "Every 800 magic damage dealt summons butterflies dealing 8% of target's Current HP as Magic Damage.",
      "triggerTags": [
        "high_hp"
      ],
      "priorityBase": 87,
      "accent": "lime"
    },
    {
      "id": "tough_boots",
      "name": "Tough Boots",
      "category": "Movement • 30% CC Reduction",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser",
        "Physical DPS",
        "Magic DPS"
      ],
      "patchNote": "Reduces crowd control & slow duration by 30% + Magic Defense. Crucial vs heavy chain-CC lineups.",
      "triggerTags": [
        "heavy_cc",
        "burst_magic"
      ],
      "priorityBase": 86,
      "accent": "cyan"
    },
    {
      "id": "winter_crown",
      "name": "Winter Crown",
      "category": "Adaptive • 2s Stasis Freeze",
      "forRoles": [
        "Magic DPS",
        "Physical DPS",
        "Fighter/Bruiser"
      ],
      "patchNote": "Adaptive Attack (Phys or Magic): Freezes you for 2s with untargetable immunity while channeling skills continue.",
      "triggerTags": [
        "burst_phys",
        "burst_magic",
        "heavy_cc"
      ],
      "priorityBase": 84,
      "accent": "sky"
    },
    {
      "id": "twilight_armor",
      "name": "Twilight Armor",
      "category": "Defense • Anti-One-Shot Cap",
      "forRoles": [
        "Tank/Roam",
        "Fighter/Bruiser"
      ],
      "patchNote": "Caps single-instance burst damage exceeding 800 HP—hard counters Lesley true-damage crits & Aldous/Brody.",
      "triggerTags": [
        "crit_basic",
        "burst_phys"
      ],
      "priorityBase": 83,
      "accent": "amber"
    }
  ]
};
