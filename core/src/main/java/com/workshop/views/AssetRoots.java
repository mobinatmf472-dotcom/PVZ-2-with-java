package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ‫پیدا کردنِ پوشه‌ی asset ها، مستقل از این‌که بازی از کجا اجرا شده باشد.‬
 *
 * ‫علتِ وجودِ این کلاس: در پروژه‌های libGDX (خصوصا liftoff/gdx-setup) پوشه‌ی کاریِ‬
 * ‫اجرای دسکتاپ گاهی ریشه‌ی پروژه است و گاهی خودِ پوشه‌ی assets. یعنی مسیرِ‬
 * ‫Gdx.files.internal("assets/Exports") در یکی جواب می‌دهد و در دیگری اصلا وجود ندارد،‬
 * ‫و نتیجه‌اش همان «هیچ تصویری نشان داده نمی‌شود» است (چون UiAssets خاموش می‌ماند).‬
 * <p>
 * ‫این کلاس همه‌ی حالت‌های ممکن را به‌ترتیب امتحان می‌کند و اولین پوشه‌ای را که واقعا‬
 * ‫محتوای درست دارد برمی‌گرداند، و اگر هیچ‌کدام نبود لیستِ مسیرهای امتحان‌شده را در‬
 * ‫کنسول چاپ می‌کند تا معلوم شود پوشه را کجا باید بگذاری.‬
 */
public final class AssetRoots {

    /** ‫اجازه‌ی تعیینِ دستیِ مسیر با -Dpvz.ui.exports=... یا -Dpvz.assets=...‬ */
    public static final String PROP_UI_EXPORTS = "pvz.ui.exports";
    public static final String PROP_PAM_ASSETS = "pvz.assets";

    /** ‫شرطِ درست بودنِ یک پوشه (مثلا این‌که داخلش پوشه‌های ATLASIMAGE_... باشد).‬ */
    public interface Check {
        boolean isValid(FileHandle candidate);
    }

    private AssetRoots() {
    }

    /**
     * @param label       ‫اسمِ نمایشی برای لاگ (مثلا "UiAssets").‬
     * @param configured  ‫مسیری که در Main نوشته شده (مثلا "assets/Exports").‬
     * @param systemProp  ‫اسمِ system property برای بازنویسیِ مسیر؛ می‌تواند null باشد.‬
     * @param check       ‫شرطِ معتبر بودنِ پوشه.‬
     * @return ‫اولین پوشه‌ی معتبر یا null.‬
     */
    public static FileHandle resolve(String label, String configured, String systemProp, Check check) {
        List<FileHandle> candidates = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();

        String override = systemProp == null ? null : System.getProperty(systemProp);
        if (override != null && !override.trim().isEmpty()) {
            addAbsolute(candidates, seen, override.trim());
        }

        for (String path : variants(configured)) {
            addInternal(candidates, seen, path);
            addLocal(candidates, seen, path);
            addAbsolute(candidates, seen, path);
        }

        List<String> tried = new ArrayList<>();
        for (FileHandle candidate : candidates) {
            tried.add(candidate.type() + ":" + candidate.path());
            try {
                if (!candidate.exists()) continue;
                if (check != null && !check.isValid(candidate)) {
                    // ‫شاید یک لایه اضافه دارد (Exports/Exports یا assets/assets).‬
                    FileHandle nested = nested(candidate, check);
                    if (nested != null) {
                        System.out.println(label + ": using asset root " + nested);
                        return nested;
                    }
                    continue;
                }
                System.out.println(label + ": using asset root " + candidate);
                return candidate;
            } catch (Exception ignored) {
                // ‫این کاندید قابلِ خواندن نبود؛ برو بعدی.‬
            }
        }

        // ‫آخرین تلاش: از ریشه‌های معمول به طور بازگشتی می‌گردیم.‬
        String[] scanBases = {".", "assets", "assets/assets", "core/assets", ".."};
        for (String base : scanBases) {
            FileHandle baseHandle = null;
            try {
                baseHandle = Gdx.files.internal(base);
                if (!baseHandle.exists()) baseHandle = Gdx.files.local(base);
            } catch (Exception ignored) {
                baseHandle = null;
            }
            if (baseHandle == null) continue;
            try {
                if (!baseHandle.exists() || !baseHandle.isDirectory()) continue;
                if (check != null && check.isValid(baseHandle)) {
                    System.out.println(label + ": using asset root (deep scan) " + baseHandle);
                    return baseHandle;
                }
                FileHandle found = check == null ? null : nested(baseHandle, check, 0);
                if (found != null) {
                    System.out.println(label + ": using asset root (deep scan) " + found);
                    return found;
                }
            } catch (Exception ignored) {
                // ‫این ریشه قابلِ گشتن نبود.‬
            }
        }

        System.err.println(label + ": asset folder not found. tried -> " + tried
                + "  | working dir = " + new java.io.File(".").getAbsolutePath()
                + "  | hint: put the folder next to the game or run with -D" + systemProp + "=<absolute path>");
        return null;
    }

    /** ‫تا سه لایه پایین‌تر را هم می‌گردد (پوشه‌ی هم‌نام یا زیرپوشه‌ها).‬ */
    private static FileHandle nested(FileHandle folder, Check check) {
        return nested(folder, check, 0);
    }

    private static FileHandle nested(FileHandle folder, Check check, int depth) {
        if (depth > 3) return null;
        try {
            FileHandle sameName = folder.child(folder.name());
            if (sameName.exists() && sameName.isDirectory() && check.isValid(sameName)) return sameName;

            for (FileHandle child : folder.list()) {
                if (!child.isDirectory()) continue;
                if (check.isValid(child)) return child;
                FileHandle deeper = nested(child, check, depth + 1);
                if (deeper != null) return deeper;
            }
        } catch (Exception ignored) {
            // ‫لیست‌کردن ممکن نبود.‬
        }
        return null;
    }

    /** ‫حالت‌های مختلفِ همان مسیر: با/بدون پیشوندِ assets و یک پوشه بالاتر.‬ */
    private static List<String> variants(String configured) {
        List<String> out = new ArrayList<>();
        if (configured == null || configured.trim().isEmpty()) return out;

        String path = configured.trim().replace('\\', '/');
        while (path.endsWith("/")) path = path.substring(0, path.length() - 1);

        addUnique(out, path);
        if (path.startsWith("assets/")) addUnique(out, path.substring("assets/".length()));

        // ‫مهم: بعضی پروژه‌ها یک لایه‌ی assets درونِ assets دارند،‬
        // ‫پس "assets/Exports" روی دیسک می‌شود "assets/assets/Exports".‬
        addUnique(out, "assets/" + path);

        String leaf = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : path;
        addUnique(out, leaf);
        addUnique(out, "assets/" + leaf);
        addUnique(out, "assets/assets/" + leaf);
        addUnique(out, "../" + path);
        addUnique(out, "../assets/" + leaf);
        addUnique(out, "../assets/assets/" + leaf);
        addUnique(out, "../../" + path);
        addUnique(out, "core/assets/" + path);
        addUnique(out, "core/assets/" + leaf);
        addUnique(out, "core/assets/assets/" + leaf);
        addUnique(out, "lwjgl3/" + leaf);
        addUnique(out, "lwjgl3/assets/" + leaf);
        return out;
    }

    private static void addUnique(List<String> list, String value) {
        if (value != null && !value.isEmpty() && !list.contains(value)) list.add(value);
    }

    private static void addInternal(List<FileHandle> out, Set<String> seen, String path) {
        try {
            add(out, seen, Gdx.files.internal(path));
        } catch (Exception ignored) {
        }
    }

    private static void addLocal(List<FileHandle> out, Set<String> seen, String path) {
        try {
            add(out, seen, Gdx.files.local(path));
        } catch (Exception ignored) {
        }
    }

    private static void addAbsolute(List<FileHandle> out, Set<String> seen, String path) {
        try {
            java.io.File file = new java.io.File(path);
            if (file.isAbsolute()) add(out, seen, Gdx.files.absolute(file.getPath()));
            else add(out, seen, Gdx.files.absolute(file.getAbsolutePath()));
        } catch (Exception ignored) {
        }
    }

    private static void add(List<FileHandle> out, Set<String> seen, FileHandle handle) {
        String key = handle.type() + ":" + handle.path();
        if (seen.add(key)) out.add(handle);
    }
}
