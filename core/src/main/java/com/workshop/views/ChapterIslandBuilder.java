package com.workshop.views;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.views.pam.PamOrImage;
import com.workshop.views.pam.WorldMapAssets;
import com.workshop.views.ui.UiAssets;
import com.workshop.views.ui.UiButton;
import com.workshop.views.ui.UiFonts;

import java.util.List;

final class ChapterIslandBuilder {

    interface FocusRequest {
        void focus(int index);
    }

    private final Skin skin;
    private final List<Texture> ownedTextures;
    private final FocusRequest onFocus;

    ChapterIslandBuilder(Skin skin, List<Texture> ownedTextures, FocusRequest onFocus) {
        this.skin = skin;
        this.ownedTextures = ownedTextures;
        this.onFocus = onFocus;
    }

    Actor buildIsland(Chapter chapter, int index, int distance) {
        boolean focused = distance == 0;
        boolean unlocked = chapter.isUnlocked();

        Table island = new Table();
        island.center();
        island.add(islandStack(chapter, focused, unlocked)).grow().row();

        if (!focused) {
            addSideName(island, chapter, index);
            return island;
        }

        Label name = new Label(chapter.getChapterName(), skin, "big_outline");
        name.setFontScale(UiFonts.scale(0.72f));
        name.setAlignment(Align.center);
        island.add(name).padTop(2f).row();

        if (unlocked) {
            addUnlockedDetails(island, chapter);
        } else {
            addLockedDetails(island);
        }
        return island;
    }

    private void addSideName(Table island, Chapter chapter, final int index) {
        Label sideName = new Label(shortName(chapter), skin, "secondary");
        sideName.setFontScale(UiFonts.scale(0.5f));
        sideName.setAlignment(Align.center);
        sideName.setColor(0.78f, 0.85f, 0.92f, 0.9f);
        island.add(sideName).padTop(2f).row();
        island.addListener(clickHandler(() -> onFocus.focus(index)));
    }

    private void addUnlockedDetails(Table island, final Chapter chapter) {
        island.add(difficultyRow(chapter)).padTop(2f).row();
        island.add(progressBadge(chapter)).padTop(3f).row();
        island.add(UiButton.textButton(skin, UiAssets.ALWAYS_LOADED_2,
                "PurpleButton", "PurpleButton_Down",
                chapter.getCompletedLevels() >= Chapter.IMPLEMENTED_LEVELS ? "REVIEW" : "PLAY",
                "medium", 0.5f, "purple",
                () -> Uimanager.setScreen(new ChapterLevelMapView(chapter))))
                .size(118f, 38f).padTop(5f).row();
    }

    private void addLockedDetails(Table island) {
        Label locked = new Label("Coming Soon", skin, "secondary");
        locked.setFontScale(UiFonts.scale(0.55f));
        locked.setColor(0.85f, 0.88f, 0.92f, 1f);
        island.add(locked).padTop(4f).row();

        Label hint = new Label("Finish the previous world to unlock", skin, "secondary");
        hint.setFontScale(UiFonts.scale(0.42f));
        hint.setColor(0.70f, 0.76f, 0.82f, 1f);
        island.add(hint).padTop(2f).row();
    }

    private Actor islandStack(Chapter chapter, boolean focused, boolean unlocked) {
        Stack stack = new Stack();
        addPortalLayer(stack, focused);

        Actor art = islandArt(chapter, focused);
        if (!unlocked) {
            art.setColor(0.45f, 0.52f, 0.60f, 1f);
        } else if (!focused) {
            art.setColor(0.75f, 0.80f, 0.85f, 0.85f);
        }
        stack.add(art);

        addLockLayer(stack, focused, unlocked);
        return stack;
    }

    private void addPortalLayer(Stack stack, boolean focused) {
        if (!focused) return;
        Actor portal = portalActor();
        if (portal == null) return;
        portal.getColor().a = 0.85f;
        stack.add(portal);
    }

    private void addLockLayer(Stack stack, boolean focused, boolean unlocked) {
        if (unlocked) return;
        Actor lock = lockActor();
        if (lock == null) return;
        Table lockLayer = new Table();
        lockLayer.center();
        lockLayer.add(lock).size(focused ? 90f : 55f);
        lockLayer.setTouchable(Touchable.disabled);
        stack.add(lockLayer);
    }

    private Actor portalActor() {
        // ‫تصویرِ ثابت زیر، انیمیشن روی آن → اگر PAM لود نشد صفحه خالی نمی‌ماند.‬
        return PamOrImage.of(WorldMapAssets.UNIVERSE_PORTAL, WorldMapAssets.islandClip(),
                UiAssets.UNIVERSE, WorldMapAssets.portalImageName());
    }

    private Actor lockActor() {
        return PamOrImage.of(WorldMapAssets.WORLD_LOCK, WorldMapAssets.islandClip(),
                UiAssets.UNIVERSE_LOCK, WorldMapAssets.lockImageName());
    }

    private Actor islandArt(Chapter chapter, boolean focused) {
        String pamPath = WorldMapAssets.islandPath(chapter);
        Actor island = PamOrImage.of(pamPath, WorldMapAssets.islandClip(),
                WorldMapAssets.islandAtlasHint(chapter), WorldMapAssets.islandImageName(chapter));
        if (island != null) return island;

        Image universeIcon = UiAssets.image(UiAssets.UNIVERSE, WorldMapAssets.universeIconName(chapter));
        if (universeIcon != null) return universeIcon;

        Image trophy = UiAssets.image(UiAssets.COLLECTABLE_UNIQUE, WorldMapAssets.trophyName(chapter));
        if (trophy != null) return trophy;

        Label fallback = new Label(shortName(chapter), skin, focused ? "medium" : "secondary");
        fallback.setAlignment(Align.center);
        return fallback;
    }

    private Table difficultyRow(Chapter chapter) {
        Table row = new Table();

        Label caption = new Label("Difficulty", skin, "secondary");
        caption.setFontScale(UiFonts.scale(0.48f));
        caption.setColor(0.92f, 0.94f, 0.98f, 1f);
        row.add(caption).padRight(5f);

        int tier = Math.max(1, Math.min(5, chapter.getChapterNumber() + 1));

        Actor meter = PamOrImage.of(WorldMapAssets.DIFFICULTY_METER, WorldMapAssets.islandClip(),
                UiAssets.QUESTS, WorldMapAssets.difficultyMeterImageName(tier));
        if (meter != null) {
            row.add(meter).size(96f, 24f);
            return row;
        }

        addDifficultyPeppers(row, tier);
        return row;
    }

    private void addDifficultyPeppers(Table row, int tier) {
        for (int i = 0; i < 5; i++) {
            Image pepper = UiAssets.image(UiAssets.ALWAYS_LOADED_2,
                    i < tier ? "jalapeno_difficulty_icon" : "jalapeno_difficulty_icon_bg");
            if (pepper != null) {
                if (i >= tier) pepper.setColor(1f, 1f, 1f, 0.35f);
                row.add(pepper).size(11f, 17f).padRight(1f);
            } else {
                Label star = new Label(i < tier ? "*" : ".", skin, "secondary");
                star.setFontScale(UiFonts.scale(0.5f));
                row.add(star).padRight(1f);
            }
        }
    }

    private Table progressBadge(Chapter chapter) {
        Table badge = new Table();
        Drawable plate = UiAssets.ninePatch(UiAssets.WORLDMAP_UI, "level_counter", 22, 22, 14, 14);
        badge.setBackground(plate != null ? plate : solid(0f, 0f, 0f, 0.45f));

        Image icon = UiAssets.image(UiAssets.WORLDMAP_UI, "worldkey");
        if (icon != null) badge.add(icon).size(14f, 18f).padLeft(4f);

        Label progress = new Label(
                chapter.getCompletedLevels() + "/" + Chapter.IMPLEMENTED_LEVELS, skin, "secondary");
        progress.setFontScale(UiFonts.scale(0.55f));
        progress.setColor(Color.WHITE);
        badge.add(progress).padLeft(4f).padRight(8f);
        return badge;
    }

    private String shortName(Chapter chapter) {
        String name = chapter.getChapterName();
        return name == null ? "" : name;
    }

    private Drawable solid(float r, float g, float b, float a) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(r, g, b, a);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        ownedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    private ClickListener clickHandler(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (action != null) action.run();
            }
        };
    }
}
