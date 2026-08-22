package com.workshop.views.pam;

import com.badlogic.gdx.files.FileHandle;
import pvz.libpvz.pam.PamPlayer;
import pvz.libpvz.textures.TextureBank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ‫نقطه‌ی مرکزی بارگذاری asset های واقعی بازی (کتابخانه‌ی libPVZ).‬
 *
 * ‫ساختار مورد انتظار پوشه:‬
 * ‫  <root>/RESOURCES.json (یا resources.json)‬
 * ‫  <root>/ATLASES/...‬
 * ‫  <root>/IMAGES/...‬
 */
public class PamAssets {

    /** ‫اگر asset ها نبودند false می‌ماند و همه‌جا fallback نشان داده می‌شود.‬ */
    private static boolean enabled = false;
    private static TextureBank textures;
    private static PamPlayer player;

    /** ‫اسم‌های متداولِ کلیپ در فایل‌های PAM بازی (به ترتیبِ اولویت).‬ */
    private static final String[] FALLBACK_CLIPS = {
            "animation", "idle", "Animation", "Idle", "animation2", "norm", "normal",
            "active", "Active", "unlocked_idle", "locked_idle", "loop", "default"
    };

    /** ‫کشِ اسمِ کلیپِ حل‌شده (فقط نتایجِ موفق کش می‌شوند).‬ */
    private static final Map<String, String> resolvedClips = new HashMap<>();
    /** ‫مسیرهایی که loadSync رویشان اجرا شده (موفق یا ناموفق).‬ */
    private static final Set<String> loadAttempted = new HashSet<>();
    /** ‫مسیرهایی که خودِ فایلِ PAM شان خراب/ناموجود است → دیگر تلاش نمی‌کنیم.‬ */
    private static final Set<String> brokenPaths = new HashSet<>();

    /**
     * ‫یک‌بار در Main.create() صدا زده می‌شود. اگر مسیر غلط باشد بازی کرش نمی‌کند؛‬
     * ‫فقط انیمیشن‌ها غیرفعال می‌مانند. مسیر توسط AssetRoots خودکار پیدا می‌شود.‬
     */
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

    /**
     * ‫شرطِ شناساییِ پوشه‌ی asset های PAM: داخلش ATLASES یا IMAGES باشد.‬
     */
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

    // ------------------------------------------------------------------------
    // ‫تشخیصِ خودکارِ اسمِ کلیپ‬
    // ------------------------------------------------------------------------

    /**
     * ‫پیش از هر getClip باید فایلِ PAM لود شده باشد. در libPVZ لود پیش‌فرض نامتقارن‬
     * ‫(async) است، پس getClip تا قبل از لود شدن null برمی‌گرداند — دقیقا همین باعث شده بود‬
     * ‫همه‌ی انیمیشن‌ها (حتی idle گیاهان که قطعا وجود دارد) «پیدا نشده» اعلام شوند.‬
     * <p>
     * ‫پس درست مانندِ خودِ انیمیتورهای بازی، یک‌بار loadSync می‌زنیم.‬
     */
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

    /**
     * ‫اسمِ کلیپ‌ها در فایل‌های PAM یکدست نیست (idle / animation / Active / ...) و getClip برای‬
     * ‫اسمِ اشتباه استسنا می‌پراند و درست وسطِ حلقه‌ی رندر کلِ بازی را می‌خواباند.‬
     * <p>
     * ‫این متد اول فایل را لود می‌کند، اسمِ درخواستی را امتحان می‌کند، و اگر نبود از خودِ‬
     * ‫پیامِ خطا ("available clips: [...]") لیستِ واقعی را درمی‌آورد و نزدیک‌ترین کلیپ را برمی‌گرداند.‬
     * ‫نتیجه‌ی موفق کش می‌شود؛ نتیجه‌ی ناموفق کش نمی‌شود (تا فریمِ بعد دوباره امتحان شود).‬
     */
    public static String resolveClipName(String pamPath, String requestedClip) {
        if (!enabled || player == null || pamPath == null || pamPath.isEmpty()) return null;

        String cacheKey = pamPath + "|" + requestedClip;
        String cached = resolvedClips.get(cacheKey);
        if (cached != null) return cached;
        if (brokenPaths.contains(pamPath)) return null;

        if (!ensureLoaded(pamPath)) return null;

        // ‫۱) همان اسمِ درخواستی.‬
        List<String> available = new ArrayList<>();
        try {
            if (requestedClip != null && player.getClip(pamPath, requestedClip) != null) {
                resolvedClips.put(cacheKey, requestedClip);
                return requestedClip;
            }
        } catch (Exception e) {
            available = parseAvailableClips(e.getMessage());
        }

        // ‫۲) اگر لیستِ واقعی را داریم، نزدیک‌ترین کاندید را انتخاب می‌کنیم.‬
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
                // ‫این کاندید هم نبود؛ بعدی.‬
            }
        }

        // ‫۳) هیچ کلیپی برنگشت. ممکن است فایل فقط هنوز لود نشده باشد، پس نتیجه‌ی‬
        // ‫ناموفق را کش نمی‌کنیم و همان اسمِ درخواستی را برمی‌گردانیم تا فریمِ بعد دوباره تلاش شود.‬
        return requestedClip;
    }

    /**
     * ‫از لیستِ کلیپ‌های موجود، نزدیک‌ترین‌ها به اسمِ درخواستی را مرتب می‌کند:‬
     * ‫برابریِ بی‌حساس به حروف ← شروع با همان اسم (idle → idle_stage1) ← شاملِ همان اسم.‬
     */
    private static List<String> bestMatches(List<String> available, String requestedClip) {
        List<String> ranked = new ArrayList<>();
        if (available.isEmpty()) return ranked;
        if (requestedClip == null || requestedClip.isEmpty()) {
            ranked.addAll(available);
            return ranked;
        }

        String wanted = requestedClip.toLowerCase();
        for (String name : available) if (name.toLowerCase().equals(wanted)) ranked.add(name);
        for (String name : available) if (name.toLowerCase().startsWith(wanted) && !ranked.contains(name)) ranked.add(name);
        for (String name : available) if (wanted.startsWith(name.toLowerCase()) && !ranked.contains(name)) ranked.add(name);
        for (String name : available) if (name.toLowerCase().contains(wanted) && !ranked.contains(name)) ranked.add(name);
        return ranked;
    }

    /** ‫از پیامِ "...available clips: [animation, animation2]" اسم‌ها را درمی‌آورد.‬ */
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

    /** ‫باید هر فریم صدا زده شود (بارگذاری async تکسچرها) — در Main.render() قبل از super.render().‬ */
    public static void update() {
        if (enabled && textures != null) {
            textures.update();
        }
    }
}
