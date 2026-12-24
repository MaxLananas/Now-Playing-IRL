<p align="center">
  <img src="src/main/resources/assets/nowplayingirl/icon.png" alt="Now Playing IRL" width="120">
</p>

<h1 align="center">Now Playing IRL</h1>

<p align="center">
  <strong>Your real-life music, displayed in Minecraft.</strong><br>
  Spotify, Apple Music, TIDAL, VLC, YouTube and 188 more — shown in a HUD widget with album art, artist, track and progress.
</p>

<p align="center">
  <a href="https://github.com/MaxLananas/Now-Playing-IRL/releases"><img src="https://img.shields.io/github/v/release/MaxLananas/Now-Playing-IRL?style=flat-square" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.21.6--26.3-brightgreen?style=flat-square" alt="Minecraft 1.21.6 to 26.3">
  <img src="https://img.shields.io/badge/Loader-Fabric-blue?style=flat-square" alt="Fabric Loader">
  <img src="https://img.shields.io/badge/Java-21_%2F_25-orange?style=flat-square" alt="Java 21 or 25">
  <img src="https://img.shields.io/github/downloads/MaxLananas/Now-Playing-IRL/total?style=flat-square" alt="Total downloads">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/MaxLananas/Now-Playing-IRL?style=flat-square" alt="MIT license"></a>
</p>

<p align="center">
  <img src="assets/readme/preview-playing.jpg" alt="Now Playing IRL widget while playing, in three themes" width="920">
</p>

<p align="center"><em>Widget previews, rendered from the mod's own HUD layout and themes over illustrative voxel artwork.</em></p>

<table align="center">
  <tr>
    <td align="center"><img src="assets/readme/preview-paused.jpg" alt="Widget showing the paused indicator" width="460"><br><sub>Paused: the indicator is drawn as two bars (the ❚❚ glyph is missing from Minecraft's font).</sub></td>
    <td align="center"><img src="assets/readme/preview-rotation.gif" alt="Animated preview of the rotating album cover" width="460"><br><sub>Rotating cover. Turn rotation off and it glides back upright instead of freezing mid-spin.</sub></td>
  </tr>
</table>

## Features

- **Real playback detection, per operating system** — process and window titles on Windows, MPRIS (`playerctl`) on Linux, AppleScript on macOS. Every query has a strict timeout, so a slow player can never freeze your game; off-season polling backs off to once every 5 seconds, and on macOS nothing is launched at all when no player is running.
- **Album art** — supplied by the player when possible (MPRIS artwork), otherwise looked up via the iTunes and Deezer APIs. Images are capped (256 px, 8 MB), cached with proper GPU-texture cleanup, and fall back to a vinyl record graphic when no cover is found.
- **Track info when the player exposes it** — album name, progress bar, position and a clear paused indicator (Linux/MPRIS and macOS). When nothing is playing, the widget shows a quiet "Silence..." state, or hides entirely if you prefer.
- **Customizable widget** — 12 themes, 6 screen positions, size, opacity, cover rotation speed, compact mode, scrolling text, and per-app disabling. Settings live in `config/nowplayingirl.json`.
- **Lightweight by design** — bounded caches, no per-frame allocations in the hot path, frame-rate-independent animations.

## Installation

1. Install **Fabric Loader** and **Fabric API** for your Minecraft version.
2. From the [Releases page](https://github.com/MaxLananas/Now-Playing-IRL/releases), download the jar built for your exact Minecraft version — the file name ends with `-mc<VERSION>.jar` (for example `now-playing-irl-3.1.4-mc1.21.11.jar`). Targeted hotfix releases sometimes only publish the affected versions; everything else stays on the previous release.
3. Put the jar in your `mods/` folder. Mod Menu is optional and simply adds a shortcut to the config screen.

| Minecraft | Java | Fabric Loader (min.) |
|---|---|---|
| 1.21.6 – 1.21.11 | 21 | 0.18.4 |
| 26.1 – 26.3 | 25 | 0.20.1 |

## Usage

| Key | Action |
|---|---|
| `N` | Show / hide the widget |
| `M` | Open the configuration screen |
| `,` | Cycle widget theme |

The config screen (`M`, or Mod Menu) covers everything: enable/disable, position, theme, size, opacity, rotation speed, progress bar, compact mode, hide-when-silent, scrolling text and detection interval. To ignore specific players, add their ids to `disabledApps` in `config/nowplayingirl.json`:

```json
{ "disabledApps": ["spotify", "chrome"] }
```

## Supported apps

193 apps, players and web services are recognized. On Windows, matching uses the process name (including players whose window title doesn't contain their name, like AIMP); in browsers, the service is inferred from the page title (YouTube Music, Spotify Web, Twitch…).

**The most common:** Spotify, TIDAL, Deezer, Apple Music, Amazon Music, YouTube Music, SoundCloud, Qobuz, AIMP, foobar2000, VLC, Winamp, MusicBee, Windows Media Player, PotPlayer, mpv, Kodi, Plex, Jellyfin, Clementine, Strawberry, Rhythmbox…

<details>
<summary>All recognized applications (193)</summary>

Spotify · TIDAL · Deezer · Apple Music · Amazon Music · YouTube Music · YouTube · SoundCloud · Qobuz · Napster · Pandora · Bandcamp · Audius · Mixcloud · SoundCloud Web · Spotify Web · Deezer Web · Twitch · Vimeo · Dailymotion · Audiomack · hearthis.at · SoundPlate · iHeartRadio · TuneIn · Anghami · Wynk Music · JioSaavn · Gaana · Hungama Music · NetEase Cloud Music · QQ Music · KuGou · Kuwo · VK Music · Yandex Music · Zvuk · Boomplay · Last.fm · VLC · AIMP · foobar2000 · Winamp · MusicBee · MediaMonkey · Windows Media Player · Groove Music · iTunes · PotPlayer · KMPlayer · GOM Player · MPC-HC · MPC-BE · SMPlayer · mpv · MPlayer · Kodi · Plex · Plexamp · Jellyfin · Emby · Clementine · Strawberry · Amarok · Rhythmbox · Lollypop · Elisa · Audacious · Qmmp · DeaDBeeF · Tauon Music Box · Museeks · nuclear · Aonsoku · Feishin · Navidrome Web · Subsonic Web · Airsonic Web · Sonic Kube · YouTube Music Desktop · TIDAL Hi-Fi · Deezer Desktop · Spotify-Qt · Psst · ncspot · spotify-tui · cmus · MPD (Music Player Daemon) · Cantata · Yarock · Sayonara · Strawberry Music Player · GNOME Music · Amberol · Gapless · Shortwave · Goodvibes · Radio Tray NG · Streamtuner2 · Gradio · CoreTube · Plasma Music · Vibe · Harmonoid · kew · musikcube · Termusic · mpv (CLI) · Celluloid · Clapper · Totem / Videos · Parabolic · Showtime · Dragon Player · JuK · Banshee · Exaile · Guayadeque · Quod Libet · Tomahawk · Nightingale · aTunes · JetAudio · RealPlayer · QuickTime · DivX Player · BS.Player · ALLPlayer · Zoom Player · PowerDVD · WinDVD · Soda Player · Ace Player · WebTorrent · Stremio · Popcorn Time · Butter Project · Google Chrome · Microsoft Edge · Firefox · Brave · Opera · Opera GX · Vivaldi · Arc · Safari · Chromium · Thorium · Zen Browser · Floorp · LibreWolf · Waterfox · Tor Browser · Naver Whale · Sidekick · SigmaOS · Orion · DuckDuckGo Browser · GNOME Web · Konqueror · Falkon · Midori · Min Browser · Wavebox · Station · Ferdium · Rambox · Hiri · Wave Music · Soundnode · BeardedSpice · Vox · Swinsian · Fidelio · Plexamp (macOS) · IINA · Infuse · OPlayer · nPlayer · foobar2000 (macOS) · Colibri · Audirvana · Roon · HQPlayer · JRiver Media Center · USB Audio Player · Poweramp · foobar2000 Mobile · Musicolet · BlackPlayer · Shuttle · Othello

</details>

The registry is one line per app in [`src/main/java/com/nowplayingirl/client/media/MusicApps.java`](src/main/java/com/nowplayingirl/client/media/MusicApps.java): `id | display name | Windows processes | MPRIS players (Linux) | macOS app | window-title hints`.

## Troubleshooting

**Nothing is displayed.**
Make sure the widget is enabled (`N`), that the jar matches your Minecraft version exactly, and that Fabric API is installed. On a startup crash, search `logs/latest.log` in your `.minecraft` folder for `Now Playing IRL` lines.

**macOS: no track detected (Music, Spotify…)**
macOS requires an *Automation* permission to read what's playing. The permission belongs to the app that **launches** Minecraft, not to the mod itself:

1. Launch the game once with a player running: macOS may show a prompt like "*&lt;your launcher&gt; wants to control Music*" — click OK.
2. If no prompt appears, or the widget stays empty: open **System Settings → Privacy & Security → Automation**, find the app that launches your game (Prism Launcher, the official launcher, Terminal…) and enable the player (Music, Spotify…) inside its details.
3. Switching launchers means granting the permission again for the new launcher.

The mod logs an explicit warning in `latest.log` when macOS refuses access (error `-1743`). Tip: launching the game from Terminal attributes the permission to Terminal, which is sometimes easier to manage.

**Linux: nothing is detected.**
Detection uses `playerctl` (MPRIS). Install it if needed (`sudo apt install playerctl`) and verify from a terminal while music plays: `playerctl metadata` should print the current track.

**No progress bar.**
Progress depends on what the player exposes: available via MPRIS (Linux) and AppleScript (macOS), but not from Windows window titles.

**No album art.**
Some players and web pages don't expose artwork, and lookup needs network access to the iTunes/Deezer APIs. The widget falls back to a vinyl graphic in that case; playback info still works.

**The cover was left upside-down after turning rotation off (fixed in 3.1.4).**
Older builds froze the cover at its current angle. The cover now glides back upright along the shortest path over about half a second.

**The paused indicator showed "?" instead of pause bars (fixed in 3.1.4).**
The ❚❚ glyph is missing from Minecraft's default font; the mod now draws the bars directly.

## Building from source

Prerequisites: **JDK 21** for 1.21.x, **JDK 25** for 26.x.

```bash
# 1.21.x — Java 21, root project (defaults to Minecraft 1.21.11)
./gradlew build
./gradlew build -Pminecraft_version=1.21.9 -Pyarn_mappings=1.21.9+build.1 -Pfabric_version=0.134.1+1.21.9 -Ploader_version=0.18.4

# 26.x — Java 25, mc26/ project (defaults to Minecraft 26.3)
gradle -p mc26 build
gradle -p mc26 build -Pminecraft_version=26.1 -Pfabric_version=0.145.1+26.1 -Ploader_version=0.20.1
```

All 11 versions are compiled by GitHub Actions on every push and pull request. Releases are published manually (*Actions → Build & Release → Run workflow*): leave `release_mc_versions` empty for all versions, or list specific ones (comma-separated, e.g. `1.21.9,1.21.10,1.21.11`) for a targeted hotfix. The full version matrix — Yarn mappings, Fabric API and loader per Minecraft version — is in [`versions.json`](versions.json); to support a new Minecraft version, add a row there and a matching entry in the `prepare` job of [`.github/workflows/build.yml`](.github/workflows/build.yml).

The preview images in `assets/readme/` are generated by [`render_previews.py`](assets/readme/render_previews.py), which ports the HUD layout and theme constants from the Java sources.

## Contributing

Bug reports and feature requests go to [Issues](https://github.com/MaxLananas/Now-Playing-IRL/issues). Please include your Minecraft version, mod version and operating system; for macOS, also paste what `logs/latest.log` says about Automation. Pull requests are welcome — keep changes focused and make sure the build passes for the version matrix you touched.

## License

MIT — see [`LICENSE`](LICENSE). Not affiliated with Mojang or Microsoft.
