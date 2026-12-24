# Recherche — trouver le mod « parfait » à développer
*Audit mené le 2026-12-24 via l'API GitHub (`gh api`), les classements publics Modrinth et les pages des projets. 10 rounds recherche → auto-critique, comme demandé. Objectif : un concept que la communauté va attendre avec impatience — preuve de demande à l'appui, scope tenable en solo, et un avantage injuste pour nous : la matrice 11 versions + la capture CI déjà en place dans ce repo.*

---

## 1. Ce que disent les données (GitHub, aujourd'hui)

| Mod | ★ GitHub | Issues ouvertes | Dernier push | Licence |
|---|---|---|---|---|
| Sodium (`CaffeineMC/sodium`) | 5 903 | 179 | 2026-12-18 | custom |
| Iris | 3 936 | **965** | 2026-12-23 | LGPL-3.0 |
| WorldEdit | 3 562 | 172 | 2026-12-24 | custom |
| Lithium | 2 207 | 41 | 2026-12-17 | LGPL-3.0 |
| spark | 1 357 | 137 | 2026-12-23 | GPL-3.0 |
| Litematica | 969 | **554** | 2026-10-17 | LGPL-3.0 |
| Simple Voice Chat | 758 | 0 | 2026-12-24 | none |
| Mod Menu | 688 | 118 | 2026-12-19 | MIT |
| EMI | 418 | **360** | 2026-11-22 | MIT |
| FerriteCore | 426 | 44 | 2026-03-24 *(lent)* | MIT |
| AppleSkin | 403 | 90 | 2026-12-15 | Unlicense |
| Jade | 345 | 7 | 2026-12-18 | NC-SA |
| EntityCulling | 347 | 17 | 2026-12-20 | custom |

Downloads Modrinth (publics, fin 2026) : Fabric API ~292 M, **Sodium ~256 M, Iris ~198 M**, Cloth Config ~147 M, Entity Culling ~142 M, FerriteCore ~133 M, Mod Menu ~126 M, Xaero's Minimap ~114 M, Lithium ~112 M, **AppleSkin ~100 M**, Jade ~75 M, Simple Voice Chat ~72 M, EMI ~31 M, Litematica ~26 M.

**Lectures qui comptent :**
1. **La performance écrase tout.** 6 des 10 plus téléchargés sont des mods d'optimisation. Les joueurs n'installent pas du contenu d'abord : ils installent du FPS.
2. **Stars ≠ downloads.** AppleSkin (403 ★) fait 100 M de téléchargements : un mini-mod à une feature, poli, bat les monstres de code.
3. **Les backlogs géants sont une opportunité.** Iris (965 issues), Litematica (554), EMI (360) : la maintenance réactive + les versions rapides sont un différenciateur réel.
4. **Ce que les gens aiment** : invisible-mais-mesurable (Sodium), info au crosshair sans ouvrir d'écran (Jade), une formule claire (AppleSkin : faim/saturation), recherche universelle (EMI), social (Voice Chat), blueprint visuel (Litematica).

## 2. Les 10 rounds (recherche → auto-critique → décision)

**R1 — Brainstorm (12 idées).** Minimap open-source moderne · heatmap de lag in-world · sous-titres directionnels accessibilité · recherche universelle (options/keybinds/commandes/items) · auto-clip des moments · builder blueprint collaboratif · lights dynamiques lite · « docteur conflits de touches » · marqueur de mort/cadavre waypoints · physique sonore occlusion-lite · dashboard conso/AFK · replay highlights verticaux TikTok.
*Auto-critique :* liste d'idées, pas de preuves. La moitié est « cool » mais sans demande prouvée.

**R2 — Preuve de demande.** Les chiffres ci-dessus : perf ≫ QoL ≫ contenu. Xaero (114 M), Voice Chat (72 M), Litematica (26 M) prouvent des marchés ; le lag-diagnostic a LagGoggles à **11,9 M+ sur CurseForge** (Forge 1.12, abandonné pour les versions actuelles) et Observable à 1,9 M sur Modrinth.
*Auto-critique :* LagGoggles est mort faute de portage — le besoin survit, l'offre moderne est mince. Signal fort.

**R3 — Faisabilité solo.** Minimap complète, builder collaboratif et replay vidéo (encodage MP4 embarqué) = des mois. Recherche inter-mods v1 = surface d'API ingérable. Restent les idées à boucle courte : heatmap lag, sous-titres, docteur de touches, marqueur de mort.
*Auto-critique :* même la heatmap peut exploser (profiler serveur façon spark = énorme). À cadrer strictement client.

**R4 — Concurrence réelle (le round qui tue).** Découvertes : **EchoSight** fait déjà des sous-titres directionnels avec anneau de menace pour joueurs sourds/malentendants ; **Better Subtitles** aussi. **Xaero** verrouille la minimap. **Litematica** verrouille le blueprint.
*Décision :* éliminer sous-titres (occupé, bien fait), minimap, builder. Il reste la heatmap — mais sous quelle forme ?

**R5 — Différenciation heatmap.** Observable (successeur de LagGoggles) profile les *tile entities* côté **serveur**, est gated par permissions op par défaut, dépend de Kotlin/Architectury, et ses versions Modrinth plafonnent à 1.21.4. Un « LagLens » dashboard (frame times, 1.21.1 seul) a existé ; son repo répond 404 à l'audit d'aujourd'hui. LagProfiler ne fait que des chiffres HUD.
*Décision :* **client-only, aucun serveur, aucune permission** — n'importe quel joueur diagnostique *ses propres* chutes de FPS/stutter, en visualisant dans le monde. Nom « LagLens » enterré (collision) → **StutterScope** (5 petits repos homonymes sans présence Modrinth : slug à revérifier au lancement).

**R6 — Algorithmes (le cœur techno).**
- *Ring buffer* de frame times (600 échantillons), percentiles p50/p95/p99 recalculés à 4 Hz (tri de 600 valeurs ≈ gratuit).
- *Détecteur de spikes* adaptatif : frame > max(2×p50, p50+8 ms) — les seuils fixes mentent sur les grosses machines.
- *ChunkHeatGrid* : à chaque spike, chauffage des chunks chargés/déchargés dans la fenêtre ±500 ms ; décroissance exponentielle `heat *= exp(-dt/τ)`, τ≈20 s ; élagage < 0,01. Honnêteté : étiquettes **mesuré / forte corrélation (≥3 coïncidences) / piste / indisponible** (tick serveur distant = indisponible, jamais inventé).
- *EntityDensity* : comptages par type pondérés by catégories de coût de rendu — présenté comme densité, pas comme faux µs.
- Rendu : colonnes translucides (WorldRenderEvents), hauteur ∝ heat, gradient vert→rouge + mode daltonien.

**R7 — Viralité.** Une colonne rouge de 10 blocs sur un chunk toxique = une image qui se partage. Vidéo démo évidente en 10 s : « trouve le chunk qui tue ton FPS ». Export Markdown/JSON en un clic = le rapport que les joueurs collent dans les Discords d'aide (« j'ai un rapport StutterScope »). Avant/après FPS après déplacement du chunk fautif.

**R8 — Maintenance.** Notre avantage injuste : la matrice de ce repo (11 versions, CI qui build tout, à chaque PR verte en ~1 min). FerriteCore n'a pas poussé depuis mars 2026, Observable plafonne à 1.21.4 : **arriver vite sur 1.21.11 → 26.3, et y rester**, c'est le différenciateur le plus défendable.

**R9 — Risques/légal/éthique.** Client-only, zéro lecture de packets, zéro envoi réseau : compatible EULA et serveurs publics. Observable est MPL-2.0 : on n'y touche pas, code écrit de zéro. Risque principal = faux positifs de corrélation → les étiquettes de confiance du R6, et un écran « pas encore assez de données » plutôt que des conclusions inventées.

**R10 — Scope gelé MVP (2 semaines) + critères d'arrêt.**
- Semaine 1 : J1 scaffold multi-version (calqué sur ce repo) · J2 ring buffer + percentiles · J3 spike detector + ChunkHeatGrid · J4 colonnes de rendu + toggle `F8` · J5 mini-HUD (p95 + chunk le plus chaud).
- Semaine 2 : J6 écran de config (thème existant du repo) · J7 export rapport MD/JSON · J8 capture CI (notre workflow gametest, déjà fonctionnel) · J9 matrice 11 versions dans la CI · J10 page Modrinth/CurseForge + vidéo démo sur une base « laggy » construite pour l'occasion.
- **Kill criteria** : si p95 ne distingue pas les zones laggy en test aveugle → pivot buffer d'export seul ; si le rendu coûte >0,3 ms/frame → colonnes uniquement en pause (`Échap`) ; si la matrice casse >2 versions → on livre 1.21.11 d'abord, le reste en suivi hebdo.

## 3. Le gagnant : **StutterScope**

> « Ton chunk le plus toxique, en rouge, dans le monde — sans serveur, sans permission, sans deviner. »

- **Pour qui** : tout joueur qui chute en FPS près de sa base/farm, les admins lassés de répondre « c'est quoi qui lag ? », les streamers tech.
- **MVP** : heatmap 3D de chunks (corrélation spikes↔charges), HUD p95 + top-3 chunks, rapport exportable étiqueté par confiance.
- **V1** : densité d'entités par type dans l'écran détail d'un chunk, avant/après (« marque ce chunk comme traité »), gradients daltoniens, raccourcio report→presse-papiers.
- **V2** : timings fins par renderer (mixin opt-in), intégration EMI/Jade (touche sur un bloc chaud), mode « replay de la chauffe » (rejouer l'évolution du heat).
- **Lancement** : Modrinth + CurseForge le même jour, vidéo 30 s « je trouve mon chunk toxique en 8 secondes », posts r/feedthebeast + Discords de packs. Objectif public : 100 k downloads en 30 jours si la démo mord.

## 4. Auto-critique finale (honnête)

- Observable est bon et installé dans les packs : on doit gagner sur **client-only + versions actuelles + zéro friction**, pas sur « meilleur profiler ».
- La corrélation n'est pas la causalité : sans étiquettes strictes, la communauté nous étiquettera « devinette » en une semaine.
- Le nom doit être re-vérifié (slug Modrinth/CurseForge) avant tout branding.
- Si personne ne partage de rapports, la boucle virale ne démarre pas → le bouton *copier le rapport* est une feature de Jour 7, pas un nice-to-have.

## Sources
API GitHub (métriques du 2026-12-24) · classements Modrinth publics (Fabric API ~292 M, Sodium ~256 M, Iris ~198 M…) · LagGoggles CurseForge (11,9 M+) · Observable Modrinth (1,9 M, MPL-2.0, ≤1.21.4) · EchoSight / Better Subtitles (CurseForge) · LagProfiler (Modrinth) · guide spark (règle « pick the right thread », MSPT 50 ms).
