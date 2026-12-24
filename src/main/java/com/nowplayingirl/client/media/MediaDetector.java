package com.nowplayingirl.client.media;

import com.nowplayingirl.NowPlayingIRLMod;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public abstract class MediaDetector {
    public abstract MediaInfo detect();

    /** Apps the user disabled in the config (by id); checked once per poll, no allocation in hot path when empty. */
    public static volatile Set<String> disabledApps = Set.of();

    static boolean disabled(MusicApps.App a) {
        return a != null && disabledApps.contains(a.id());
    }

    public static MediaDetector create() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) return new WindowsMediaDetector();
        if (os.contains("mac")) return new MacOSMediaDetector();
        return new LinuxMediaDetector();
    }
}

/**
 * macOS detector — fixed for issue #11 (Apple Music never detected, no
 * Automation prompt, no error in the log).
 *
 * <p>Root causes of the old version:
 * <ul>
 *   <li>It spawned {@code osascript} on <b>every</b> poll with one giant script
 *       telling ~30 applications, killed after 1200&nbsp;ms — often before the
 *       query even reached the playing app, and triggering Automation checks
 *       for every installed player.</li>
 *   <li>All errors were swallowed (stderr merged into stdout, empty result =
 *       silence), so a macOS Automation denial (-1743) was invisible. TCC
 *       grants attach to whatever launched the JVM (Prism Launcher, Terminal…)
 *       and cannot always show a prompt from a non-bundled Java process.</li>
 * </ul>
 *
 * <p>This version first checks (via {@link ProcessHandle}) which scriptable
 * players are actually running — nothing running, nothing to query, no
 * process spawned at all — then asks only those apps, by absolute
 * {@code /usr/bin/osascript} path, one script line per {@code -e}. Per-app
 * AppleScript errors are reported back in-band so a denial is logged once,
 * clearly, with the exact System Settings fix. Paused tracks, album,
 * position and duration are reported too.
 */
class MacOSMediaDetector extends MediaDetector {
    private static final String OSASCRIPT = "/usr/bin/osascript";
    private static final long TIMEOUT_MS = 5000;
    private static final long FAILURE_LOG_INTERVAL_MS = 600_000;

    private volatile String lastFailureSignature;
    private volatile long lastFailureLogMs;

    @Override
    public MediaInfo detect() {
        List<MusicApps.App> candidates = runningScriptableApps();
        if (candidates.isEmpty()) return null; // no player process: don't spawn anything

        List<String> cmd = new ArrayList<>();
        cmd.add(OSASCRIPT);
        cmd.add("-e");
        cmd.add("set errInfo to \"\"");
        for (MusicApps.App app : candidates) {
            for (String line : scriptLines(app)) {
                cmd.add("-e");
                cmd.add(line);
            }
        }
        cmd.add("-e");
        cmd.add("return errInfo");

        ProcessRunner.Result result = ProcessRunner.runResult(cmd, TIMEOUT_MS);
        if (result.timedOut()) {
            logFailure("timeout", "macOS media query timed out after " + TIMEOUT_MS + "ms while querying " + displayNames(candidates)
                    + ". If macOS shows an Automation prompt, please approve it — it can take a few seconds to answer.");
            return null;
        }
        if (result.error() != null) {
            logFailure("spawn", "Could not start " + OSASCRIPT + ": " + result.error());
            return null;
        }
        String out = result.stdout().trim();
        if (out.startsWith("error|")) {
            String detail = out.substring("error|".length()).trim();
            if (detail.contains("-1743") || detail.toLowerCase(Locale.ROOT).contains("not authorized")) {
                logFailure("denied", "macOS denied Automation access (" + detail + "). Now Playing IRL cannot query the playing app"
                        + " until you allow it: open System Settings → Privacy & Security → Automation, find the app that launches"
                        + " Minecraft (e.g. Prism Launcher or Terminal) and enable the music app(s) below it (Music, Spotify…)."
                        + " Note: the grant belongs to your launcher, so you must re-allow it after switching launchers.");
            } else {
                logFailure("script-error", "macOS media script reported an error: " + detail);
            }
            return null;
        }
        if (!out.isEmpty()) {
            MediaInfo media = parse(out);
            if (media != null) {
                clearFailure();
                return media;
            }
            NowPlayingIRLMod.LOGGER.debug("macOS: unparsable osascript output: {}", out);
            return null;
        }
        if (!result.ok()) {
            logFailure("exit", "osascript failed (exit " + result.exitCode() + "): " + firstLine(result.stderr()));
            return null;
        }
        clearFailure(); // clean run, nothing playing
        return null;
    }

    /** Scriptable players (deduplicated by macOS app name) whose process is alive. */
    private static List<MusicApps.App> runningScriptableApps() {
        Set<String> commands = new LinkedHashSet<>();
        try (var processes = ProcessHandle.allProcesses()) {
            processes.forEach(ph -> {
                ProcessHandle.Info info = ph.info();
                StringBuilder sb = new StringBuilder();
                info.command().ifPresent(sb::append);
                info.commandLine().ifPresent(line -> sb.append(' ').append(line));
                if (sb.length() > 0) commands.add(sb.toString().toLowerCase(Locale.ROOT));
            });
        } catch (Throwable ignored) {
            // ProcessHandle unavailable: fall through with an empty snapshot.
        }
        List<MusicApps.App> running = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (MusicApps.App app : MusicApps.APPS) {
            if (app.macApp() == null || app.macApp().isBlank() || disabled(app)) continue;
            String needle = app.macApp().toLowerCase(Locale.ROOT);
            if (!seen.add(needle)) continue; // e.g. Deezer + Deezer Desktop share one app
            for (String command : commands) {
                if (command.contains("/" + needle + ".app/") || command.endsWith("/" + needle)
                        || command.contains("/" + needle + " ")) {
                    running.add(app);
                    break;
                }
            }
        }
        return running;
    }

    private static List<String> scriptLines(MusicApps.App app) {
        String name = app.macApp().replace("\\", "").replace("\"", "'");
        // Protocol: id|state|artist|title|album|positionSeconds|durationSeconds
        return List.of(
                "try",
                "tell application \"" + name + "\"",
                "if it is running then",
                "set st to player state",
                "if st is playing or st is paused then",
                "set ct to current track",
                "set an to artist of ct",
                "if an is missing value then set an to \"\"",
                "set tn to name of ct",
                "if tn is missing value then set tn to \"\"",
                "set alb to \"\"",
                "try",
                "set alb to album of ct",
                "end try",
                "set pos to -1",
                "try",
                "set pos to player position",
                "end try",
                "set dur to -1",
                "try",
                "set dur to duration of ct",
                "end try",
                "return \"" + app.id() + "|\" & (st as text) & \"|\" & an & \"|\" & tn & \"|\" & alb & \"|\" & (pos as text) & \"|\" & (dur as text)",
                "end if",
                "end if",
                "end tell",
                "on error eMsg number eNum",
                "if errInfo is \"\" then set errInfo to \"" + name + " (\" & eNum & \")\"",
                "end try");
    }

    private static MediaInfo parse(String out) {
        String[] p = out.split("\\|", -1);
        if (p.length < 4) return null;
        MusicApps.App app = MusicApps.byId(p[0].trim());
        if (app == null || disabled(app)) return null;
        MediaInfo media = new MediaInfo(p[3].trim(), p[2].trim(), app.display());
        media.setAppId(app.id());
        media.setPlaying(!"paused".equalsIgnoreCase(p[1].trim()));
        if (p.length > 4 && !p[4].isBlank()) media.setAlbum(p[4].trim());
        if (p.length > 5) media.setPositionMs(parseSecondsToMs(p[5]));
        if (p.length > 6) media.setDurationMs(parseSecondsToMs(p[6]));
        return media.hasValidInfo() ? media : null;
    }

    private static long parseSecondsToMs(String value) {
        try {
            // AppleScript renders reals with the system locale decimal separator.
            double seconds = Double.parseDouble(value.trim().replace(',', '.'));
            return seconds >= 0 ? Math.round(seconds * 1000.0) : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    private static String displayNames(List<MusicApps.App> apps) {
        StringBuilder sb = new StringBuilder();
        for (MusicApps.App app : apps) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(app.macApp());
        }
        return sb.toString();
    }

    private void logFailure(String signature, String message) {
        long now = System.currentTimeMillis();
        if (signature.equals(lastFailureSignature) && now - lastFailureLogMs < FAILURE_LOG_INTERVAL_MS) return;
        lastFailureSignature = signature;
        lastFailureLogMs = now;
        NowPlayingIRLMod.LOGGER.warn(message);
    }

    private void clearFailure() {
        if (lastFailureSignature != null) {
            lastFailureSignature = null;
            NowPlayingIRLMod.LOGGER.debug("macOS media detection is working again");
        }
    }

    private static String firstLine(String s) {
        if (s == null || s.isBlank()) return "(no stderr)";
        int nl = s.indexOf('\n');
        return nl >= 0 ? s.substring(0, nl).trim() : s.trim();
    }
}

// ---------- Linux: ONE playerctl process for every MPRIS player (was: 3+ per player) ----------
class LinuxMediaDetector extends MediaDetector {
    private static final String SEP = "\u001f";
    private static final String FORMAT = "{{playerName}}" + SEP + "{{status}}" + SEP + "{{xesam:artist}}" + SEP
            + "{{xesam:title}}" + SEP + "{{xesam:album}}" + SEP + "{{mpris:artUrl}}" + SEP + "{{position}}" + SEP + "{{mpris:length}}";
    private volatile boolean warnedMissingPlayerctl;

    @Override
    public MediaInfo detect() {
        ProcessRunner.Result result = ProcessRunner.runResult(List.of("playerctl", "-a", "metadata", "--format", FORMAT), 2000);
        if (result.error() != null) {
            if (!warnedMissingPlayerctl) {
                warnedMissingPlayerctl = true;
                NowPlayingIRLMod.LOGGER.warn("playerctl not found — install it (e.g. 'sudo apt install playerctl') "
                        + "for media detection on Linux. " + result.error());
            }
            return null;
        }
        String out = result.stdout();
        if (out.isBlank()) return null; // no players (playerctl exits non-zero with a stderr note: normal)
        MediaInfo best = null;
        for (String line : out.split("\\R")) {
            String[] f = line.split(SEP, -1);
            if (f.length < 4) continue;
            MusicApps.App app = MusicApps.byLinuxPlayer(f[0].trim());
            String display = app != null ? app.display() : cap(f[0].trim());
            if (app != null && disabled(app)) continue;
            boolean playing = f[1].trim().equalsIgnoreCase("Playing");
            String artist = f[2].trim(), title = f[3].trim();
            if (title.isEmpty()) continue;
            if (artist.isEmpty()) artist = display;
            MediaInfo m = new MediaInfo(title, artist, display);
            if (app != null) m.setAppId(app.id());
            if (f.length > 4) m.setAlbum(f[4].trim());
            if (f.length > 5 && !f[5].isBlank()) m.setArtUrl(f[5].trim());
            try {
                if (f.length > 6 && !f[6].isBlank()) m.setPositionMs(Long.parseLong(f[6].trim()) / 1000);
                if (f.length > 7 && !f[7].isBlank()) m.setDurationMs(Long.parseLong(f[7].trim()) / 1000);
            } catch (NumberFormatException ignored) {
            }
            m.setPlaying(playing);
            if (playing) return m;
            if (best == null) best = m;
        }
        return best;
    }

    private String cap(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
