package com.workshop.views;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamOrImage;
import com.workshop.views.pam.WorldMapAssets;
import com.workshop.views.ui.CurvedBand;
import com.workshop.views.ui.UiAssets;

/**
 * ‫سازنده‌ی گره‌های مرحله، صخره‌ها، جزیره‌های تزیینی و نوارِ مسیر.‬
 * ‫از ChapterLevelMapView جدا شده تا هر دو کلاس زیرِ محدودیتِ لینتر بمانند.‬
 * ‫رفتار، اندازه‌ها و ترتیبِ لایه‌ها دقیقا مانندِ نسخه‌ی قبل است.‬
 */
final class ChapterMapNodeBuilder {

    static final float NODE = 142f;
    static final float BOSS_NODE = 200f;

    /** ‫اجرا شدنِ یک مرحله وقتی روی گره‌ی باز کلیک می‌شود.‬ */
    interface LevelLauncher {
        void play(int level);
    }

    private final Chapter chapter;
    private final Skin skin;
    private final Stage stage;
    private final LevelLauncher launcher;

    ChapterMapNodeBuilder(Chapter chapter, Skin skin, Stage stage, LevelLauncher launcher) {
        this.chapter = chapter;
        this.skin = skin;
        this.stage = stage;
        this.launcher = launcher;
    }

    // ----------------------------------------------------------- level nodes

    /**
     * ‫یک گره‌ی مرحله: درخش/گره/پاف/قفل و شماره‌ی مرحله روی آن.‬
     */
    Actor buildLevelNode(int level, boolean boss) {
        boolean notImplemented = level > Chapter.IMPLEMENTED_LEVELS;
        boolean completed = level <= chapter.getCompletedLevels();
        boolean unlocked = !notImplemented && chapter.isLevelUnlocked(level);

        Stack stack = new Stack();
        addPlayableGlow(stack, unlocked, completed);
        stack.add(buildNodeLayer(level, boss, completed, unlocked));
        addCompletedPoof(stack, completed);
        addLockLayer(stack, boss, unlocked, notImplemented);
        stack.add(buildNumberLayer(level, boss, unlocked));
        attachNodeClick(stack, level, unlocked, notImplemented);
        return stack;
    }

    /** ‫درخشِ زیرِ مرحله‌ی قابلِ‌بازی (GROWING_PLANT_SLOT).‬ */
    private void addPlayableGlow(Stack stack, boolean unlocked, boolean completed) {
        if (!unlocked || completed) return;
        Actor glow = PamOrImage.of(WorldMapAssets.GROWING_PLANT_SLOT,
                WorldMapAssets.islandClip(), UiAssets.WORLDMAP_SPINE, "level_node_203x211");
        if (glow == null) return;
        glow.setColor(0.65f, 1f, 0.65f, 0.75f);
        glow.setTouchable(Touchable.disabled);
        stack.add(glow);
    }

    /**
     * ‫خودِ گره. مهم: تصاویر/PAM مربوط به زامباس فقط و فقط روی مرحله‌ی آخرِ چپتر‬
     * ‫می‌آید؛ بقیه‌ی مراحل همیشه LEVEL_NODE هستند.‬
     */
    private Table buildNodeLayer(int level, boolean boss, boolean completed, boolean unlocked) {
        boolean zomboss = boss && level == Chapter.LEVELS_PER_CHAPTER;
        String nodePam = zomboss ? WorldMapAssets.zombossNodePath(chapter) : WorldMapAssets.LEVEL_NODE;
        Actor node = PamOrImage.of(nodePam, nodeClip(zomboss, completed, unlocked),
                UiAssets.WORLDMAP_SPINE, WorldMapAssets.levelNodeImageName(zomboss));

        Table nodeLayer = new Table();
        if (node != null) {
            nodeLayer.add(node).size(boss ? BOSS_NODE * 0.8f : NODE * 0.72f).center();
            return nodeLayer;
        }
        // ‫آخرین خطِ دفاع: دکمه‌ی متنی تا هر مرحله در هر حالت قابلِ دیدن و کلیک باشد.‬
        TextButton fallback = new TextButton(String.valueOf(level), skin, unlocked ? "green" : "brown");
        fallback.getLabel().setAlignment(Align.center);
        nodeLayer.add(fallback).size(boss ? 96f : 76f).center();
        return nodeLayer;
    }

    private String nodeClip(boolean zomboss, boolean completed, boolean unlocked) {
        if (zomboss) {
            return completed ? "defeated" : WorldMapAssets.zombossActiveClip(chapter);
        }
        if (completed) return "finished";
        if (unlocked) return "unlocked_animation";
        return "locked_idle";
    }

    /** ‫پافِ دود روی مراحلِ تمام‌شده (PLANT_POOF).‬ */
    private void addCompletedPoof(Stack stack, boolean completed) {
        if (!completed) return;
        Actor poof = PamOrImage.of(WorldMapAssets.PLANT_POOF, WorldMapAssets.islandClip(),
                UiAssets.WORLDMAP_SPINE, "level_node_97x71");
        if (poof == null) return;
        poof.setColor(1f, 1f, 1f, 0.55f);
        poof.setTouchable(Touchable.disabled);
        stack.add(poof);
    }

    /** ‫قفل: مراحلِ بسته LOCK_ANIMS ، مراحلِ پیاده‌نشده SLOT_LOCK_SMALL.‬ */
    private void addLockLayer(Stack stack, boolean boss, boolean unlocked, boolean notImplemented) {
        if (unlocked) return;
        String lockPam = notImplemented ? WorldMapAssets.SLOT_LOCK_SMALL : WorldMapAssets.LOCK_ANIMS;
        Actor lock = PamOrImage.of(lockPam, WorldMapAssets.islandClip(),
                UiAssets.ALWAYS_LOADED, WorldMapAssets.smallLockImageName());
        if (lock == null) {
            lock = PamOrImage.of(WorldMapAssets.WORLD_LOCK, WorldMapAssets.islandClip(),
                    UiAssets.UNIVERSE_LOCK, WorldMapAssets.lockImageName());
        }
        if (lock == null) return;
        lock.setTouchable(Touchable.disabled);
        Table lockLayer = new Table();
        lockLayer.add(lock).size(boss ? 70f : 46f).center();
        stack.add(lockLayer);
    }

    /** ‫شماره‌ی مرحله دقیقا مانندِ تصویر، روی گره.‬ */
    private Table buildNumberLayer(int level, boolean boss, boolean unlocked) {
        Table numberLayer = new Table();
        numberLayer.center();
        Label number = new Label(String.valueOf(level), skin, "medium_outline");
        number.setFontScale(boss ? 0.72f : 0.58f);
        number.setAlignment(Align.center);
        if (!unlocked) number.setColor(0.75f, 0.78f, 0.82f, 1f);
        numberLayer.add(number).padTop(boss ? 24f : 16f);
        numberLayer.setTouchable(Touchable.disabled);
        return numberLayer;
    }

    /** ‫کلیکِ کلِ گره (نه فقط خودِ انیمیشن) تا زدنِ مرحله راحت باشد.‬ */
    private void attachNodeClick(Stack stack, final int level, boolean unlocked,
                                 final boolean notImplemented) {
        if (unlocked) {
            stack.addListener(clickHandler(() -> launcher.play(level)));
            return;
        }
        stack.addListener(clickHandler(() -> Uimanager.showToast(stage,
                notImplemented ? "This level is coming soon" : "Finish the previous level first", false)));
    }

    // ------------------------------------------------------------ path & art

    /**
     * ‫مسیرِ بینِ دو گره: هاله‌ی زیگ‌زاگِ سفید روی پرتوِ MAP_PATH.‬
     * ‫زیگ‌زاگ حتما دیده می‌شود چون خودمان رسمش می‌کنیم و به asset وابسته نیست.‬
     */
    Actor pathBeam(int fromLevel) {
        boolean lit = fromLevel < Chapter.IMPLEMENTED_LEVELS && chapter.isLevelUnlocked(fromLevel + 1);

        Stack stack = new Stack();
        // ‫گره‌های زوج بالاترند؛ پس نوار از ۱→۲ بالا می‌رود، از ۲→۳ پایین می‌آید.‬
        boolean risesRight = fromLevel % 2 == 1;
        // ‫انحنا همیشه رو به بالایِ مسیر است تا مانندِ پلِ قوسی دیده شود.‬
        Table bandLayer = new Table();
        bandLayer.add(new CurvedBand(7f, lit, risesRight, true)).grow();
        stack.add(bandLayer);

        stack.setTouchable(Touchable.disabled);
        return stack;
    }

    /**
     * ‫سطحِ زیرِ گرهِ آبی: همان PAM ها، ولی فقط فریمِ اول (انیمیشن پخش نمی‌شود)‬
     * ‫تا سطح کاملا ثابت باشد.‬
     */
    Actor surfaceActor(String[] pamPaths, String[] imageNames, String atlasHint, int index) {
        String pam = (pamPaths != null && index < pamPaths.length) ? pamPaths[index] : null;
        String png = (imageNames != null && index < imageNames.length) ? imageNames[index] : null;
        Actor actor = PamOrImage.stillOf(pam, WorldMapAssets.islandClip(), atlasHint, png);
        if (actor != null) {
            actor.setTouchable(Touchable.disabled);
        }
        return actor;
    }

    /**
     * ‫خروارِ صخره‌ی دورِ هر گره: چند تکه‌ی کوچک و بزرگ در چند جای مختلف.‬
     * ‫همه ثابت و غیرِقابلِ‌کلیک‌اند، و هر مرحله ترکیبِ خودش را دارد تا تکراری نشود.‬
     */
    Actor rockCluster(String[] pamPaths, String[] imageNames, String atlasHint, int level) {
        int count = pamPaths == null ? 0 : pamPaths.length;
        if (count == 0) return null;

        Stack cluster = new Stack();
        boolean any = false;

        // ‫چهار تکه‌ی پراکنده: پایین‌چپ، بالا‌راست، بالا‌چپ، پایین‌راست.‬
        float[] widths = {0.72f, 0.54f, 0.46f, 0.62f};
        float[] heights = {0.52f, 0.40f, 0.34f, 0.46f};
        int[] aligns = {Align.bottomLeft, Align.topRight, Align.topLeft, Align.bottomRight};
        float[] padX = {-34f, 30f, 22f, -26f};
        float[] padY = {18f, -26f, -14f, 12f};

        for (int i = 0; i < aligns.length; i++) {
            Actor rock = surfaceActor(pamPaths, imageNames, atlasHint, (level + i) % count);
            if (rock == null) continue;
            // ‫تکه‌های دور کمی محوترند تا عمق حس شود.‬
            rock.setColor(0.82f, 0.87f, 0.94f, 0.85f);
            Table layer = new Table();
            layer.align(aligns[i]);
            layer.add(rock)
                    .size(NODE * widths[i], NODE * heights[i])
                    .padLeft(padX[i]).padTop(padY[i]);
            cluster.add(layer);
            any = true;
        }

        if (!any) return null;
        cluster.setTouchable(Touchable.disabled);
        return cluster;
    }

    /** ‫جزیره‌ی تزیینیِ شماره‌ی index از لیستِ ANIM های همان دنیا.‬ */
    Actor decorActor(String[] pamPaths, String[] imageNames, String atlasHint, int index) {
        String pam = (pamPaths != null && index < pamPaths.length) ? pamPaths[index] : null;
        String png = (imageNames != null && index < imageNames.length) ? imageNames[index] : null;
        Actor actor = PamOrImage.of(pam, WorldMapAssets.islandClip(), atlasHint, png);
        if (actor != null) {
            actor.setColor(0.78f, 0.84f, 0.92f, 0.9f);
            actor.setTouchable(Touchable.disabled);
        }
        return actor;
    }

    private ClickListener clickHandler(Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }
}
