<p align="center">
  <img src="src/main/resources/assets/nowplayingirl/icon.png" alt="Now Playing IRL" width="120">
</p>

<h1 align="center">Now Playing IRL</h1>

<p align="center">
  <strong>Your real-life music, displayed in Minecraft.</strong><br>
  La musique que tu écoutes pour de vrai — Spotify, Apple Music, TIDAL, VLC, YouTube… —
  dans un widget avec pochette d'album, artiste, titre et progression.
</p>

<p align="center">
  <a href="https://github.com/MaxLananas/Now-Playing-IRL/releases"><img src="https://img.shields.io/github/v/release/MaxLananas/Now-Playing-IRL?style=flat-square" alt="Dernière release"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.21.6_--_26.3-brightgreen?style=flat-square" alt="Minecraft 1.21.6 → 26.3">
  <img src="https://img.shields.io/badge/Loader-Fabric-blue?style=flat-square" alt="Fabric Loader">
  <img src="https://img.shields.io/badge/Java-21_%2F_25-orange?style=flat-square" alt="Java 21 / 25">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/MaxLananas/Now-Playing-IRL?style=flat-square" alt="Licence MIT"></a>
</p>

## Fonctionnalités

- **Détection réelle, par système** : processus et fenêtres sous Windows, MPRIS sous Linux, AppleScript sous macOS — une seule requête par poll, avec délais stricts (le jeu ne peut jamais être bloqué par un lecteur).
- **Pochette d'album** : fournie par le lecteur quand il le permet (MPRIS), sinon recherchée via les API iTunes/Deezer. Cache borné, textures libérées proprement.
- **Progression, album et état pause** quand le lecteur les expose (Linux MPRIS, macOS).
- **Widget personnalisable** : 12 thèmes, 6 positions, taille, opacité, vitesse de rotation de la pochette, mode compact, texte défilant, masquage quand rien ne joue.
- **Polling adaptatif** : rapide juste après un changement de titre, ralenti (jusqu'à 5 s) quand rien ne joue. Sur macOS, aucun processus n'est lancé si aucun lecteur ne tourne.

## Installation

| Minecraft | Java requis | Fabric Loader |
|---|---|---|
| 1.21.6 → 1.21.11 | 21 | ≥ 0.18.4 |
| 26.1 → 26.3 | 25 | ≥ 0.20.1 |

1. Installe **Fabric Loader** et **Fabric API** pour ta version de Minecraft.
2. Télécharge le jar qui correspond exactement à ta version depuis les [Releases](https://github.com/MaxLananas/Now-Playing-IRL/releases) — le nom se termine par `-mc<VERSION>.jar` (ex. `now-playing-irl-3.1.3-mc1.21.11.jar`). Attention : un correctif ciblé ne publie parfois que les versions concernées ; les autres restent sur la release précédente.
3. Place-le dans ton dossier `mods/`. Mod Menu est optionnel (accès à l'écran de config depuis le menu des mods).

## Touches

| Touche | Action |
|---|---|
| `N` | Afficher / masquer le widget |
| `M` | Ouvrir la configuration |
| `,` | Changer de thème |

## Applications supportées

193 applications, lecteurs et services web reconnus. Sous Windows, la correspondance se fait par nom de processus (y compris les lecteurs dont le titre de fenêtre ne contient pas leur nom, comme AIMP) ; dans les navigateurs, le service est déduit du titre (YouTube, YouTube Music, Spotify Web, Twitch…).

**Les plus courantes :** Spotify, TIDAL, Deezer, Apple Music, Amazon Music, YouTube Music, SoundCloud, Qobuz, AIMP, foobar2000, VLC, Winamp, MusicBee, Windows Media Player, PotPlayer, mpv, Kodi, Plex, Jellyfin, Clementine, Strawberry, Rhythmbox…

<details>
<summary>Toutes les applications reconnues (193)</summary>

Spotify · TIDAL · Deezer · Apple Music · Amazon Music · YouTube Music · YouTube · SoundCloud · Qobuz · Napster · Pandora · Bandcamp · Audius · Mixcloud · SoundCloud Web · Spotify Web · Deezer Web · Twitch · Vimeo · Dailymotion · Audiomack · hearthis.at · SoundPlate · iHeartRadio · TuneIn · Anghami · Wynk Music · JioSaavn · Gaana · Hungama Music · NetEase Cloud Music · QQ Music · KuGou · Kuwo · VK Music · Yandex Music · Zvuk · Boomplay · Last.fm · VLC · AIMP · foobar2000 · Winamp · MusicBee · MediaMonkey · Windows Media Player · Groove Music · iTunes · PotPlayer · KMPlayer · GOM Player · MPC-HC · MPC-BE · SMPlayer · mpv · MPlayer · Kodi · Plex · Plexamp · Jellyfin · Emby · Clementine · Strawberry · Amarok · Rhythmbox · Lollypop · Elisa · Audacious · Qmmp · DeaDBeeF · Tauon Music Box · Museeks · nuclear · Aonsoku · Feishin · Navidrome Web · Subsonic Web · Airsonic Web · Sonic Kube · YouTube Music Desktop · TIDAL Hi-Fi · Deezer Desktop · Spotify-Qt · Psst · ncspot · spotify-tui · cmus · MPD (Music Player Daemon) · Cantata · Yarock · Sayonara · Strawberry Music Player · GNOME Music · Amberol · Gapless · Shortwave · Goodvibes · Radio Tray NG · Streamtuner2 · Gradio · CoreTube · Plasma Music · Vibe · Harmonoid · kew · musikcube · Termusic · mpv (CLI) · Celluloid · Clapper · Totem / Videos · Parabolic · Showtime · Dragon Player · JuK · Banshee · Exaile · Guayadeque · Quod Libet · Tomahawk · Nightingale · aTunes · JetAudio · RealPlayer · QuickTime · DivX Player · BS.Player · ALLPlayer · Zoom Player · PowerDVD · WinDVD · Soda Player · Ace Player · WebTorrent · Stremio · Popcorn Time · Butter Project · Google Chrome · Microsoft Edge · Firefox · Brave · Opera · Opera GX · Vivaldi · Arc · Safari · Chromium · Thorium · Zen Browser · Floorp · LibreWolf · Waterfox · Tor Browser · Naver Whale · Sidekick · SigmaOS · Orion · DuckDuckGo Browser · GNOME Web · Konqueror · Falkon · Midori · Min Browser · Wavebox · Station · Ferdium · Rambox · Hiri · Wave Music · Soundnode · BeardedSpice · Vox · Swinsian · Fidelio · Plexamp (macOS) · IINA · Infuse · OPlayer · nPlayer · foobar2000 (macOS) · Colibri · Audirvana · Roon · HQPlayer · JRiver Media Center · USB Audio Player · Poweramp · foobar2000 Mobile · Musicolet · BlackPlayer · Shuttle · Othello

</details>

La liste est extensible en **une ligne par application** dans [`src/main/java/com/nowplayingirl/client/media/MusicApps.java`](src/main/java/com/nowplayingirl/client/media/MusicApps.java) : `id | nom affiché | processus Windows | joueurs MPRIS (Linux) | app macOS | indices de titre de fenêtre`.

## Configuration

Ouvre l'écran de config avec `M` (ou via Mod Menu) : activation du widget, position, thème, taille, opacité, rotation de la pochette, barre de progression, mode compact, masquage quand rien ne joue, texte défilant et intervalle de détection.

Les réglages sont stockés dans `config/nowplayingirl.json`. Pour ignorer certaines applications, ajoute leurs ids (voir la liste dans `MusicApps.java`) :

```json
{ "disabledApps": ["spotify", "chrome"] }
```

## Dépannage

**Rien ne s'affiche.**
Vérifie que le widget est activé (`N`), que le jar correspond bien à ta version de Minecraft, et que Fabric API est installé. En cas de crash au démarrage, le fichier `logs/latest.log` de ton dossier `.minecraft` contient le détail — cherche les lignes `Now Playing IRL`.

**macOS : aucun titre détecté (Music, Spotify…).**
macOS exige une autorisation *Automation* pour lire ce qui joue. Elle est accordée à l'application qui **lance** Minecraft, pas au mod lui-même :

1. Lance le jeu une fois avec un lecteur en cours de lecture : macOS peut afficher une demande « *&lt;ton lanceur&gt;* souhaite contrôler *Music* » — clique sur **OK**.
2. Sans demande, ou si le widget reste vide : ouvre **Réglages Système → Confidentialité et sécurité → Automation**, cherche l'application qui lance ton jeu (Prism Launcher, le lanceur officiel, Terminal…) et active le lecteur concerné (Music, Spotify…) dans son détail.
3. Si tu changes de lanceur, l'autorisation est à refaire pour le nouveau.

Le mod écrit un avertissement explicite dans `logs/latest.log` quand macOS refuse l'accès (erreur `-1743`). Astuce : lancer le jeu depuis Terminal attribue l'autorisation à Terminal.

**Linux : rien n'est détecté.**
La détection Linux utilise `playerctl` (MPRIS), à installer si besoin : `sudo apt install playerctl`. Vérifie ensuite dans un terminal, pendant une lecture : `playerctl metadata` doit afficher le titre.

**Pas de barre de progression.**
Elle dépend des informations fournies par le lecteur : disponibles via MPRIS (Linux) et AppleScript (macOS), mais pas pour les titres de fenêtres Windows.

## Versions de Minecraft supportées

**1.21.6 → 1.21.11** (mappings Yarn, Java 21) et **26.1, 26.1.1, 26.1.2, 26.2, 26.3** (mappings officiels Mojang, Java 25, projet dédié `mc26/`). Le détail par version (yarn, Fabric API, loader) est dans [`versions.json`](versions.json) et dans le workflow GitHub Actions. Sur 26.x, lance le jeu avec **Java 25** et **Fabric Loader 0.20.1+**.

## Compilation

Prérequis : JDK 21 pour les 1.21.x, JDK 25 pour les 26.x.

```bash
# 1.21.x — Java 21 (par défaut : Minecraft 1.21.11)
./gradlew build
./gradlew build -Pminecraft_version=1.21.9 -Pyarn_mappings=1.21.9+build.1 -Pfabric_version=0.134.1+1.21.9 -Ploader_version=0.18.4

# 26.x — Java 25, projet mc26/ (par défaut : Minecraft 26.3)
gradle -p mc26 build
gradle -p mc26 build -Pminecraft_version=26.1 -Pfabric_version=0.145.1+26.1 -Ploader_version=0.20.1 -Pmod_version=3.1.3
```

Chaque version est compilée par GitHub Actions à chaque push/PR. La release se lance manuellement (*Actions → Build &amp; Release → Run workflow*) : champ `release_mc_versions` vide pour toutes les versions, ou liste séparée par des virgules (ex. `1.21.9,1.21.10,1.21.11`) pour ne publier qu'un correctif ciblé. Pour ajouter une version de Minecraft : une ligne dans `versions.json` + une ligne dans la table `ALL` du job `prepare` de [`.github/workflows/build.yml`](.github/workflows/build.yml).

## Contribuer

Les demandes de fonctionnalités et les rapports de bug se font dans les [Issues](https://github.com/MaxLananas/Now-Playing-IRL/issues) — précise ta version de Minecraft, celle du mod, ton système d'exploitation et, pour macOS, ce que dit `logs/latest.log` au sujet d'Automation.

## Licence

MIT — voir [`LICENSE`](LICENSE).
