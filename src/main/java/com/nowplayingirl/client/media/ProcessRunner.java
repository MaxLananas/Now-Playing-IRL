package com.nowplayingirl.client.media;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Runs a helper process with a hard timeout (never hangs the polling thread).
 *
 * <p>stdout and stderr are captured separately (up to a cap) so callers can
 * parse clean output <em>and</em> diagnose failures (e.g. macOS Automation
 * denial, missing {@code playerctl}) instead of silently returning nothing.
 * Reader threads are dedicated daemons — never the common ForkJoinPool, whose
 * workers used to block in {@code readAllBytes()} on every poll.
 */
public final class ProcessRunner {
    private ProcessRunner() {
    }

    private static final int MAX_CAPTURE_BYTES = 128 * 1024;

    /** @param error non-null when the process could not even be started (e.g. binary not found) */
    public record Result(String stdout, String stderr, int exitCode, boolean timedOut, String error) {
        public boolean ok() {
            return !timedOut && error == null && exitCode == 0;
        }

        static Result failure(String error) {
            return new Result("", "", -1, false, error);
        }
    }

    public static Result runResult(List<String> cmd, long timeoutMs) {
        Process process;
        try {
            process = new ProcessBuilder(cmd).redirectErrorStream(false).start();
        } catch (Exception e) {
            return Result.failure(String.valueOf(e));
        }
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        Thread outReader = startReader(process.getInputStream(), outBuf, "NowPlayingIRL-ProcessStdout");
        Thread errReader = startReader(process.getErrorStream(), errBuf, "NowPlayingIRL-ProcessStderr");
        try {
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                joinQuietly(outReader, 200);
                joinQuietly(errReader, 200);
                return new Result(decode(outBuf), decode(errBuf), -1, true, null);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            return new Result(decode(outBuf), decode(errBuf), -1, true, "interrupted");
        }
        // Process exited: pipes reach EOF promptly. Give readers a grace period
        // (a grandchild holding the pipe must not block us — daemon threads are
        // abandoned and die at EOF).
        joinQuietly(outReader, 500);
        joinQuietly(errReader, 500);
        return new Result(decode(outBuf), decode(errBuf), process.exitValue(), false, null);
    }

    /** Backwards-compatible helper: stdout only (trimmed), "" on any failure. */
    public static String run(List<String> cmd, long timeoutMs) {
        Result r = runResult(cmd, timeoutMs);
        return (r.timedOut() || r.error() != null) ? "" : r.stdout().trim();
    }

    private static Thread startReader(InputStream in, ByteArrayOutputStream buf, String name) {
        Thread t = new Thread(() -> {
            byte[] chunk = new byte[8192];
            try {
                int n;
                while ((n = in.read(chunk)) != -1) {
                    synchronized (buf) {
                        int room = MAX_CAPTURE_BYTES - buf.size();
                        if (room > 0) buf.write(chunk, 0, Math.min(room, n));
                    }
                }
            } catch (Exception ignored) {
                // Stream closed by destroyForcibly(): normal on timeout paths.
            }
        }, name);
        t.setDaemon(true);
        t.start();
        return t;
    }

    private static void joinQuietly(Thread t, long ms) {
        try {
            t.join(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String decode(ByteArrayOutputStream buf) {
        synchronized (buf) {
            return buf.toString(StandardCharsets.UTF_8);
        }
    }
}
