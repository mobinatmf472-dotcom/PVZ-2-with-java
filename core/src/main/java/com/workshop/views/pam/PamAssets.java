package com.workshop.views.pam;

import com.badlogic.gdx.files.FileHandle;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.*;


public class PamAssets {


    private static boolean enabled = false;
    private static TextureBank textures;
    private static PamPlayer player;


    private static final String[] FALLBACK_CLIPS = {
        "animation", "idle", "Animation", "Idle", "animation2", "norm", "normal",
        "active", "Active", "unlocked_idle", "locked_idle", "loop", "default"
    };


    private static final Map<String, String> resolvedClips = new HashMap<>();

    private static final Set<String> loadAttempted = new HashSet<>();

    private static final Set<String> brokenPaths = new HashSet<>();


    public static void init(String assetsRootPath, boolean internal) {
        try {
            FileHandle root = com.workshop.views.AssetRoots.resolve("PamAssets", assetsRootPath,
                com.workshop.views.AssetRoots.PROP_PAM_ASSETS, PamAssets::looksLikePamRoot);
            if (root == null) {
                throw new IllegalArgumentException("assets root not found for '" + assetsRootPath
                    + "' (internal=" + internal + ")");
            }
            textures = new TextureBank("768", root);
            player = new PamPlayer(textures, root);
            enabled = true;
            System.out.println("PamAssets: loaded successfully from " + root
                + " (atlases found: " + textures.getResourceIndex().imageCount() + " images indexed)");
        } catch (Exception e) {
            System.err.println("PamAssets: could not load PvZ assets from '" + assetsRootPath
                + "' (internal=" + internal + ") - creature animations will be disabled. Reason: " + e);
            e.printStackTrace();
            enabled = false;
        }
    }


    private static boolean looksLikePamRoot(FileHandle folder) {
        try {
            if (!folder.isDirectory()) return false;
            boolean atlases = folder.child("ATLASES").exists() || folder.child("atlases").exists();
            boolean images = folder.child("IMAGES").exists() || folder.child("images").exists()
                || folder.child("IMAGES.768").exists();
            return atlases || images;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static TextureBank textures() {
        return textures;
    }

    public static PamPlayer player() {
        return player;
    }


    private static boolean ensureLoaded(String pamPath) {
        if (brokenPaths.contains(pamPath)) return false;
        if (loadAttempted.add(pamPath)) {
            try {
                player.loadSync(pamPath);
            } catch (Exception e) {
                System.err.println("PamAssets: could not load PAM file " + pamPath + " - " + e);
                brokenPaths.add(pamPath);
                return false;
            }
        }
        return true;
    }


    public static String resolveClipName(String pamPath, String requestedClip) {
        if (!enabled || player == null || pamPath == null || pamPath.isEmpty()) return null;

        String cacheKey = pamPath + "|" + requestedClip;
        String cached = resolvedClips.get(cacheKey);
        if (cached != null) return cached;
        if (brokenPaths.contains(pamPath)) return null;

        if (!ensureLoaded(pamPath)) return null;


        List<String> available = new ArrayList<>();
        try {
            if (requestedClip != null && player.getClip(pamPath, requestedClip) != null) {
                resolvedClips.put(cacheKey, requestedClip);
                return requestedClip;
            }
        } catch (Exception e) {
            available = parseAvailableClips(e.getMessage());
        }


        Set<String> candidates = new LinkedHashSet<>(bestMatches(available, requestedClip));
        for (String fallback : FALLBACK_CLIPS) candidates.add(fallback);
        candidates.addAll(available);

        for (String candidate : candidates) {
            if (candidate == null || candidate.isEmpty() || candidate.equals(requestedClip)) continue;
            try {
                if (player.getClip(pamPath, candidate) != null) {
                    System.out.println("PamAssets: clip '" + requestedClip + "' not found in " + pamPath
                        + " - using '" + candidate + "' instead.");
                    resolvedClips.put(cacheKey, candidate);
                    return candidate;
                }
            } catch (Exception ignored) {

            }
        }


        return requestedClip;
    }


    private static List<String> bestMatches(List<String> available, String requestedClip) {
        List<String> ranked = new ArrayList<>();
        if (available.isEmpty()) return ranked;
        if (requestedClip == null || requestedClip.isEmpty()) {
            ranked.addAll(available);
            return ranked;
        }

        String wanted = requestedClip.toLowerCase();
        for (String name : available) if (name.toLowerCase().equals(wanted)) ranked.add(name);
        for (String name : available)
            if (name.toLowerCase().startsWith(wanted) && !ranked.contains(name)) ranked.add(name);
        for (String name : available)
            if (wanted.startsWith(name.toLowerCase()) && !ranked.contains(name)) ranked.add(name);
        for (String name : available)
            if (name.toLowerCase().contains(wanted) && !ranked.contains(name)) ranked.add(name);
        return ranked;
    }


    private static List<String> parseAvailableClips(String message) {
        List<String> names = new ArrayList<>();
        if (message == null) return names;

        int open = message.indexOf('[');
        int close = message.lastIndexOf(']');
        if (open < 0 || close <= open) return names;

        for (String part : message.substring(open + 1, close).split(",")) {
            String name = part.trim();
            if (!name.isEmpty()) names.add(name);
        }
        return names;
    }


    public static void update() {
        if (enabled && textures != null) {
            textures.update();
        }
    }
}
