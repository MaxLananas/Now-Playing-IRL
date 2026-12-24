## Now Playing IRL 3.1.4 — Rotation fix, pause icon, README overhaul

Download the `.jar` matching your Minecraft version below and drop it in your `mods/` folder (Fabric Loader + Fabric API required).

### Fixed
- **Album rotation stuck upside-down**: turning rotation off used to freeze the cover at whatever angle it was at (reported by dawnyuhh). The cover now glides back upright along the shortest path (~0.5 s). The config-screen preview behaves the same way.
- **Pause indicator showed "?"**: the ❚❚ glyph is missing from Minecraft's default font. The pause bars are now drawn as plain rectangles, and so is the floating note in the idle ("Silence...") state. The config screen title no longer uses the same missing glyph pair either.

### Improved
- **Window-title parsing**: stacked suffixes like "Artist - Song - Spotify - YouTube Music" are now fully cleaned (the cleanup repeats until stable instead of stopping after a single pass).

### Documentation
- The README was rewritten in English with widget previews (including an animated rotation preview), a full compatibility table, and expanded troubleshooting (macOS Automation permission, Linux `playerctl`, missing album art/progress).

All 11 Minecraft versions are included in this release.
