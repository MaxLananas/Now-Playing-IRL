## 🎵 Now Playing IRL 3.1.3 — Correctifs macOS, progression et robustesse

**Choisis le `.jar` qui correspond à ta version de Minecraft** et place-le dans ton dossier `mods/` (Fabric Loader + Fabric API requis).

### 🐛 macOS : Apple Music et les autres lecteurs enfin détectés (#11)
- Le détecteur macOS ne lance plus `osascript` toutes les secondes sur une trentaine d'applications avec un délai de 1,2 s qui tuait la requête avant la réponse — et il ne reste plus muet en cas d'échec. Il vérifie d'abord quels lecteurs tournent réellement, n'interroge qu'eux (`/usr/bin/osascript`, délai 5 s), remonte aussi l'album, la position, la durée et l'état en pause, et écrit un avertissement clair dans les logs si macOS refuse l'autorisation Automation.
- ⚠️ **Premier lancement sur macOS** : le système peut demander l'autorisation de contrôler Music/Spotify à l'application qui lance Minecraft (Prism Launcher, Terminal…). Marche à suivre dans le README, section « Dépannage ».

### 🔧 Autres correctifs
- **Barre de progression Linux (MPRIS)** : elle ne se figeait plus sur la première position détectée.
- **Mémoire GPU** : les pochettes évincées du cache libèrent désormais leur texture (elles fuyaient en VRAM), les images sont redimensionnées à 256 px max et plafonnées à 8 Mo.
- **Config** : sauvegarde atomique ; une config corrompue est sauvegardée en `nowplayingirl.json.bak` au lieu d'être écrasée par les valeurs par défaut.
- **Écran de configuration (1.21.x)** : le bouton « Album Art » était recouvert par les boutons du dessous — il est de nouveau accessible.
- **Titres Windows** : « Artist - Title » ne coupe plus les mots contenant un tiret (ex. *Mother-in-Law*), et les regex des navigateurs ne sont plus recompilées à chaque poll.
- **Animations** du widget indépendantes du framerate (120 Hz ne va plus deux fois plus vite).
- **Processus externes** (`playerctl`, `osascript`) : stdout/stderr séparés et bornés, et un `playerctl` manquant est signalé une fois dans les logs au lieu d'échouer en silence.

### Rappel
11 versions supportées : **1.21.6 → 1.21.11** (Java 21) et **26.1 → 26.3** (Java 25, Loader 0.20.1+). Cette release publie les 11 jars, car les correctifs touchent le code partagé entre toutes les versions. 193 applications musicales reconnues (Spotify, TIDAL, AIMP, VLC, YouTube…), 12 thèmes, pochettes d'album.
