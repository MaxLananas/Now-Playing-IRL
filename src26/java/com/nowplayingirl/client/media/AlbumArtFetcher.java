package com.nowplayingirl.client.media;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nowplayingirl.NowPlayingIRLMod;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Album-art pipeline: player-provided artwork (MPRIS {@code mpris:artUrl} /
 * {@code file://}) → iTunes Search → Deezer search.
 *
 * <p>Hardening vs. the original version:
 * <ul>
 *   <li>Evicted cache entries now <b>release their GPU texture</b>
 *       ({@code destroyTexture}); previously only the map entry was dropped and
 *       textures leaked in VRAM for the whole session.</li>
 *   <li>Images are downscaled to at most 256px (the widget draws ~50px) —
 *       a 3000px local cover no longer uploads a multi-MB texture. Downloads
 *       over 8&nbsp;MB are rejected before decoding.</li>
 *   <li>Tracks with no artwork are negative-cached so replaying them doesn't
 *       re-hit both APIs every time.</li>
 *   <li>{@code ImageIO}-undecodable formats fall back to NativeImage (STB)
 *       raw decoding instead of failing silently, and null images from
 *       {@code ImageIO.read} no longer NPE.</li>
 * </ul>
 */
public class AlbumArtFetcher {

    private static final String ITUNES_API = "https://itunes.apple.com/search";
    private static final String DEEZER_API = "https://api.deezer.com/search";
    private static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;
    private static final int MAX_TEXTURE_DIMENSION = 256;
    private static final int MAX_CACHE_ENTRIES = 48;
    private static final int MAX_MISSES = 128;

    private final HttpClient httpClient;
    private final ExecutorService executor;
    private final Map<String, Identifier> cache = Collections.synchronizedMap(
            new LinkedHashMap<String, Identifier>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Identifier> eldest) {
                    if (size() > MAX_CACHE_ENTRIES) {
                        releaseTextureOnClient(eldest.getValue());
                        return true;
                    }
                    return false;
                }
            });
    private final Set<String> misses = Collections.synchronizedSet(new LinkedHashSet<>());
    private final Set<String> inFlight = ConcurrentHashMap.newKeySet();
    private final AtomicInteger textureCounter = new AtomicInteger(0);

    public AlbumArtFetcher() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.executor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "NowPlayingIRL-ArtFetcher");
            t.setDaemon(true);
            return t;
        });
    }

    public void fetchAsync(MediaInfo media, Consumer<Identifier> callback) {
        if (media == null || !media.hasValidInfo()) {
            callback.accept(null);
            return;
        }
        String cacheKey = normalize(media.getArtist()) + "|" + normalize(media.getTitle());
        Identifier cached = cache.get(cacheKey);
        if (cached != null) {
            callback.accept(cached);
            return;
        }
        synchronized (misses) {
            if (misses.contains(cacheKey)) {
                callback.accept(null);
                return;
            }
        }
        if (!inFlight.add(cacheKey)) return; // already fetching this track
        try {
            executor.submit(() -> {
                Identifier texture = null;
                try {
                    // 0. Artwork URL provided directly by the player (MPRIS mpris:artUrl) - no search needed
                    String artUrl = (media.getArtUrl() != null && !media.getArtUrl().isBlank()) ? media.getArtUrl() : null;
                    if (artUrl == null) artUrl = fetchFromItunes(media.getArtist(), media.getTitle());
                    if (artUrl == null) artUrl = fetchFromDeezer(media.getArtist(), media.getTitle());
                    if (artUrl != null) texture = downloadAndRegisterTexture(artUrl);
                    if (texture != null) cache.put(cacheKey, texture);
                } catch (Exception e) {
                    NowPlayingIRLMod.LOGGER.debug("Failed to fetch album art: {}", e.getMessage());
                } finally {
                    inFlight.remove(cacheKey);
                }
                if (texture == null) addMiss(cacheKey);
                try {
                    callback.accept(texture);
                } catch (Throwable ignored) {
                    // A broken callback must never kill the fetcher thread silently.
                }
            });
        } catch (RejectedExecutionException e) {
            inFlight.remove(cacheKey);
            callback.accept(null);
        }
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private void addMiss(String cacheKey) {
        synchronized (misses) {
            misses.add(cacheKey);
            while (misses.size() > MAX_MISSES) {
                Iterator<String> it = misses.iterator();
                if (!it.hasNext()) break;
                it.next();
                it.remove();
            }
        }
    }

    private String fetchFromItunes(String artist, String title) {
        try {
            String query = URLEncoder.encode(artist + " " + title, StandardCharsets.UTF_8);
            String url = ITUNES_API + "?term=" + query + "&media=music&limit=1";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                if (json == null) return null;
                JsonArray results = json.getAsJsonArray("results");
                if (results != null && results.size() > 0) {
                    JsonObject first = results.get(0).getAsJsonObject();
                    JsonElement art = first.get("artworkUrl100");
                    if (art != null && art.isJsonPrimitive()) {
                        // Obtenir une image plus grande
                        return art.getAsString().replace("100x100", "300x300");
                    }
                }
            }
        } catch (Exception e) {
            NowPlayingIRLMod.LOGGER.debug("iTunes API error: {}", e.getMessage());
        }
        return null;
    }

    private String fetchFromDeezer(String artist, String title) {
        try {
            String query = URLEncoder.encode(artist + " " + title, StandardCharsets.UTF_8);
            String url = DEEZER_API + "?q=" + query + "&limit=1";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                if (json == null) return null;
                JsonArray data = json.getAsJsonArray("data");
                if (data != null && data.size() > 0) {
                    JsonObject first = data.get(0).getAsJsonObject();
                    JsonObject album = first.getAsJsonObject("album");
                    if (album != null) {
                        JsonElement cover = album.get("cover_medium");
                        if (cover != null && cover.isJsonPrimitive()) return cover.getAsString();
                    }
                }
            }
        } catch (Exception e) {
            NowPlayingIRLMod.LOGGER.debug("Deezer API error: {}", e.getMessage());
        }
        return null;
    }

    private Identifier downloadAndRegisterTexture(String imageUrl) {
        try {
            byte[] imageData;
            if (imageUrl.startsWith("file://")) {
                Path path = Path.of(URI.create(imageUrl));
                if (Files.size(path) > MAX_IMAGE_BYTES) {
                    NowPlayingIRLMod.LOGGER.debug("Album art too large, skipping: {}", imageUrl);
                    return null;
                }
                imageData = Files.readAllBytes(path);
            } else {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(imageUrl))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();
                HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() != 200) return null;
                imageData = response.body();
            }
            if (imageData == null || imageData.length == 0 || imageData.length > MAX_IMAGE_BYTES) {
                NowPlayingIRLMod.LOGGER.debug("Album art empty or too large ({} bytes), skipping", imageData == null ? -1 : imageData.length);
                return null;
            }
            return registerBytes(imageData);
        } catch (Exception e) {
            NowPlayingIRLMod.LOGGER.debug("Failed to download image: {}", e.getMessage());
            return null;
        }
    }

    private Identifier registerBytes(byte[] imageData) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
            if (image == null) {
                // ImageIO couldn't decode it (format/plugin missing): let
                // NativeImage (STB) have a go at the raw bytes instead.
                return registerTextureBytes(imageData);
            }
            image = downscale(image, MAX_TEXTURE_DIMENSION);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "PNG", baos)) return null;
            return registerTextureBytes(baos.toByteArray());
        } catch (Exception e) {
            NowPlayingIRLMod.LOGGER.debug("Failed to decode album art: {}", e.getMessage());
            return null;
        }
    }

    private static BufferedImage downscale(BufferedImage image, int maxDimension) {
        int w = image.getWidth(), h = image.getHeight();
        if (Math.max(w, h) <= maxDimension) return image;
        double scale = maxDimension / (double) Math.max(w, h);
        int nw = Math.max(1, (int) Math.round(w * scale));
        int nh = Math.max(1, (int) Math.round(h * scale));
        BufferedImage scaled = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, 0, 0, nw, nh, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    private Identifier registerTextureBytes(byte[] bytes) {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return null;
        int id = textureCounter.incrementAndGet();
        Identifier textureId = Identifier.fromNamespaceAndPath(NowPlayingIRLMod.MOD_ID, "dynamic/album_" + id);
        CountDownLatch latch = new CountDownLatch(1);
        Identifier[] result = {null};
        client.execute(() -> {
            try {
                NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes));
                DynamicTexture texture = new DynamicTexture(() -> "nowplayingirl-album", image);
                client.getTextureManager().register(textureId, texture);
                result[0] = textureId;
            } catch (Exception e) {
                NowPlayingIRLMod.LOGGER.debug("Failed to register album texture: {}", e.getMessage());
            } finally {
                latch.countDown();
            }
        });
        try {
            if (latch.await(5, TimeUnit.SECONDS)) return result[0];
            // Timed out: the queued task may still register an orphan texture.
            NowPlayingIRLMod.LOGGER.debug("Timed out registering album texture");
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private void releaseTextureOnClient(Identifier textureId) {
        if (textureId == null) return;
        try {
            Minecraft client = Minecraft.getInstance();
            if (client == null) return;
            client.execute(() -> {
                try {
                    // Mojang names are official at runtime on 26.x, so looking the
                    // release method up by name is safe here (unlike Yarn/Intermediary).
                    // The texture API moved again in 26.4, so try the known names
                    // and degrade to a debug log instead of ever crashing.
                    Object textureManager = client.getTextureManager();
                    for (String name : new String[]{"destroyTexture", "releaseTexture", "release"}) {
                        try {
                            textureManager.getClass().getMethod(name, Identifier.class).invoke(textureManager, textureId);
                            return;
                        } catch (NoSuchMethodException ignored) {
                        }
                    }
                    NowPlayingIRLMod.LOGGER.debug("No texture release method found; album texture {} stays loaded", textureId);
                } catch (Throwable e) {
                    NowPlayingIRLMod.LOGGER.debug("Failed to release album texture {}: {}", textureId, e.getMessage());
                }
            });
        } catch (Throwable ignored) {
            // Client already shutting down: nothing to release into.
        }
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    public void clearCache() {
        List<Identifier> evicted;
        synchronized (cache) {
            evicted = new ArrayList<>(cache.values());
            cache.clear();
        }
        synchronized (misses) {
            misses.clear();
        }
        evicted.forEach(this::releaseTextureOnClient);
    }
}
