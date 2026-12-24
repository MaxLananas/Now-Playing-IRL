<p align="center">
  <img src="src/main/resources/assets/nowplayingirl/icon.png" alt="Now Playing IRL" width="110">
</p>

<h1 align="center">Now Playing IRL</h1>

<p align="center"><strong>Your real-life music. In your Minecraft HUD.</strong></p>

<p align="center">
  <a href="https://github.com/MaxLananas/Now-Playing-IRL/releases"><img src="https://img.shields.io/github/v/release/MaxLananas/Now-Playing-IRL?style=flat-square" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.21.6--26.3-brightgreen?style=flat-square" alt="Minecraft 1.21.6 to 26.3">
  <img src="https://img.shields.io/badge/Loader-Fabric-blue?style=flat-square" alt="Fabric Loader">
  <img src="https://img.shields.io/badge/Java-21_%2F_25-orange?style=flat-square" alt="Java 21 or 25">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/MaxLananas/Now-Playing-IRL?style=flat-square" alt="MIT license"></a>
</p>

<p align="center">
  <img src="assets/readme/in-game/playing-wide.jpg" alt="Now Playing IRL widget in game: Crawling by Linkin Park, cover spinning" width="920">
</p>

<p align="center"><sub>Real in-game capture (Minecraft 1.21.11). Screenshots are taken headless in CI — see <em>Building</em>.</sub></p>

<table align="center">
  <tr>
    <td align="center"><img src="assets/readme/in-game/paused.jpg" alt="Widget in paused state" width="460"><br><sub>Paused — the indicator is drawn as two bars.</sub></td>
    <td align="center"><img src="assets/readme/in-game/config.jpg" alt="Configuration screen with live preview" width="460"><br><sub>Config screen (<code>M</code>) with live preview.</sub></td>
  </tr>
</table>

## What it does

- **Detects what's playing** on Windows (process/window titles), Linux (MPRIS via `playerctl`), macOS (AppleScript) — **193 apps and services**.
- **Shows it all**: spinning album cover (player-provided or looked up via iTunes/Deezer), title, artist, album, progress bar, pause state.
- **Yours to tune**: 12 themes, 6 positions, size, opacity, rotation speed, compact mode, scrolling text — `M` in game, or `config/nowplayingirl.json`.
- **Never freezes your game**: strict query timeouts, adaptive polling, bounded caches with proper GPU-texture cleanup.

## Install

1. **Fabric Loader** + **Fabric API** for your Minecraft version.
2. Download the jar ending in `-mc<VERSION>.jar` from [Releases](https://github.com/MaxLananas/Now-Playing-IRL/releases) into `mods/`. Mod Menu is optional.

| Minecraft | Java | Fabric Loader |
|---|---|---|
| 1.21.6 – 1.21.11 | 21 | ≥ 0.18.4 |
| 26.1 – 26.3 | 25 | ≥ 0.20.1 |

Keys: `N` show/hide widget · `M` config screen · `,` cycle theme.
Ignore a player by adding its id to `"disabledApps"` in `config/nowplayingirl.json`.

## Supported apps

Spotify, TIDAL, Deezer, Apple Music, Amazon Music, YouTube Music, SoundCloud, Qobuz, AIMP, foobar2000, VLC, Winamp, MusicBee, PotPlayer, mpv, Kodi, Plex, Jellyfin, and 170+ more — see [`MusicApps.java`](src/main/java/com/nowplayingirl/client/media/MusicApps.java) for the full registry (one line per app).

<details>
<summary>All 193 recognized apps & services</summary>

Spotify · TIDAL · Deezer · Apple Music · Amazon Music · YouTube Music · YouTube · SoundCloud · Qobuz · Napster · Pandora · Bandcamp · Audius · Mixcloud · SoundCloud Web · Spotify Web · Deezer Web · Twitch · Vimeo · Dailymotion · Audiomack · hearthis.at · SoundPlate · iHeartRadio · TuneIn · Anghami · Wynk Music · JioSaavn · Gaana · Hungama Music · NetEase Cloud Music · QQ Music · KuGou · Kuwo · VK Music · Yandex Music · Zvuk · Boomplay · Last.fm · VLC · AIMP · foobar2000 · Winamp · MusicBee · MediaMonkey · Windows Media Player · Groove Music · iTunes · PotPlayer · KMPlayer · GOM Player · MPC-HC · MPC-BE · SMPlayer · mpv · MPlayer · Kodi · Plex · Plexamp · Jellyfin · Emby · Clementine · Strawberry · Amarok · Rhythmbox · Lollypop · Elisa · Audacious · Qmmp · DeaDBeeF · Tauon Music Box · Museeks · nuclear · Aonsoku · Feishin · Navidrome Web · Subsonic Web · Airsonic Web · Sonic Kube · YouTube Music Desktop · TIDAL Hi-Fi · Deezer Desktop · Spotify-Qt · Psst · ncspot · spotify-tui · cmus · MPD (Music Player Daemon) · Cantata · Yarock · Sayonara · Strawberry Music Player · GNOME Music · Amberol · Gapless · Shortwave · Goodvibes · Radio Tray NG · Streamtuner2 · Gradio · CoreTube · Plasma Music · Vibe · Harmonoid · kew · musikcube · Termusic · mpv (CLI) · Celluloid · Clapper · Totem / Videos · Parabolic · Showtime · Dragon Player · JuK · Banshee · Exaile · Guayadeque · Quod Libet · Tomahawk · Nightingale · aTunes · JetAudio · RealPlayer · QuickTime · DivX Player · BS.Player · ALLPlayer · Zoom Player · PowerDVD · WinDVD · Soda Player · Ace Player · WebTorrent · Stremio · Popcorn Time · Butter Project · Google Chrome · Microsoft Edge · Firefox · Brave · Opera · Opera GX · Vivaldi · Arc · Safari · Chromium · Thorium · Zen Browser · Floorp · LibreWolf · Waterfox · Tor Browser · Naver Whale · Sidekick · SigmaOS · Orion · DuckDuckGo Browser · GNOME Web · Konqueror · Falkon · Midori · Min Browser · Wavebox · Station · Ferdium · Rambox · Hiri · Wave Music · Soundnode · BeardedSpice · Vox · Swinsian · Fidelio · Plexamp (macOS) · IINA · Infuse · OPlayer · nPlayer · foobar2000 (macOS) · Colibri · Audirvana · Roon · HQPlayer · JRiver Media Center · USB Audio Player · Poweramp · foobar2000 Mobile · Musicolet · BlackPlayer · Shuttle · Othello

</details>

<details>
<summary>Troubleshooting</summary>

- **Nothing shows**: widget enabled (`N`)? Jar matching your exact Minecraft version? Fabric API installed? On crash, search `logs/latest.log` for `Now Playing IRL`.
- **macOS finds nothing**: macOS grants the Automation permission to the app that *launches* Minecraft (Prism, official launcher, Terminal…), not to the mod. Allow it under **System Settings → Privacy & Security → Automation** for your launcher + player. Changing launchers means re-granting. The mod logs a clear warning (`-1743`) when refused.
- **Linux finds nothing**: install `playerctl` (`sudo apt install playerctl`) and confirm `playerctl metadata` prints the track while playing.
- **No progress bar / cover**: depends on what the player exposes (progress: MPRIS & AppleScript; covers fall back to a vinyl graphic, lookup needs network).
- **Fixed in 3.1.4**: turning rotation off now glides the cover back upright instead of freezing it mid-spin; the pause indicator no longer renders as "?".

</details>

## Building

JDK 21 → `gradle build` (1.21.x) · JDK 25 → `gradle -p mc26 build` (26.x). Full version matrix: [`versions.json`](versions.json). GitHub Actions builds all 11 versions on every PR.

The screenshots above are captured automatically: the *In-game screenshots* workflow runs a Fabric client gametest under Xvfb in CI (with a fake MPRIS player) and commits the frames to the branch.

## Contributing · License

Issues and PRs welcome — include Minecraft/mod versions, OS, and relevant `latest.log` lines. MIT — see [`LICENSE`](LICENSE). Not affiliated with Mojang or Microsoft.
