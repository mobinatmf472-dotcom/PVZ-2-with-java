package com.workshop.views.screens;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.workshop.factories.PlantFactory;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.effects.Butter;
import com.workshop.models.gameModels.effects.Chilled;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.effects.Poisoned;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.entities.projectile.Projectile;
import com.workshop.models.gameModels.entities.projectile.ZombieProjectile;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.ArmorType;
import com.workshop.models.gameModels.enums.PlantProjectileType;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.ProjectileState;
import com.workshop.models.gameModels.enums.ZombieState;
import com.workshop.models.gameModels.enums.ZombieType;
import com.workshop.models.gameStrategies.miniGames.IZombieVersus;
import com.workshop.net.ServerApi;
import com.workshop.net.payload.GameSnapshot;
import com.workshop.net.payload.ReactionPayload;
import com.workshop.views.Uimanager;
import com.workshop.views.pam.CreatureAssets;
import com.workshop.views.pam.PamActor;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.EmojiTextures;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service class for IZombieVersus that owns:
 * 1. Network mirror state (snapshot send/receive/apply, dead-reckoning)
 * 2. Reaction UI state (picker, bubble, toast) and their build/show/tick logic
 * Zero game-loop or Screen lifecycle code lives here.
 */
class VersusNetService {

    // ============================================================ mirror state
    float     mirrorRemainingSeconds = IZombieVersus.MATCH_DURATION_SECONDS;
    int       mirrorZombieSun        = IZombieVersus.ZOMBIE_START_SUN;
    boolean[] mirrorBrains           = new boolean[5];
    boolean   firstSnapshotReceived  = false;

    // ============================================================ reaction UI state
    private static final String[] REACTION_TEXTS       = {"Good luck!", "Nice move!", "Oops!"};
    private static final String[] REACTION_EMOJIS      = {EmojiTextures.HAPPY, EmojiTextures.WOW, EmojiTextures.ANGRY};
    private static final String[] REACTION_STICKER_IDS = {"ZOMBIE", "PEASHOOTER", "SUNFLOWER"};
    private static final float    BUBBLE_SECONDS        = 3.5f;
    private static final float    TOAST_SECONDS         = 3.0f;

    private Table reactionPicker;
    private Table reactionBubble;
    private Label reactionBubbleSender;
    private Table reactionBubbleContent;
    private float bubbleSecondsLeft = 0f;

    private Table reactionToast;
    private Table reactionToastContent;
    private float toastSecondsLeft = 0f;

    // ============================================================ reaction UI build

    void buildReactionUi(Stage stage) {
        buildReactionPicker(stage);
        buildReactionBubble(stage);
        buildReactionToast(stage);
    }

    private void buildReactionPicker(Stage stage) {
        Skin skin = Uimanager.getSkin();
        reactionPicker = new Table();
        reactionPicker.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactionPicker.pad(10);
        reactionPicker.setVisible(false);
        reactionPicker.add(new Label("Reactions", skin, "medium")).padBottom(6).row();
        reactionPicker.add(buildTextReactions(skin)).row();
        reactionPicker.add(buildEmojiReactions()).padTop(6).row();
        reactionPicker.add(buildStickerReactions(skin)).padTop(4).row();
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.bottom().right();
        wrapper.add(reactionPicker).padBottom(128).padRight(16);
        stage.addActor(wrapper);
    }

    private Table buildTextReactions(Skin skin) {
        Table row = new Table();
        for (final String text : REACTION_TEXTS) {
            TextButton btn = new TextButton(text, skin, "brown");
            btn.addListener(VersusNetService.click(() -> sendReaction(ReactionPayload.KIND_TEXT, text)));
            row.add(btn).width(105).height(32).pad(3);
        }
        return row;
    }

    private Table buildEmojiReactions() {
        Table row = new Table();
        for (final String eid : REACTION_EMOJIS) {
            Table cell = new Table();
            cell.add(EmojiTextures.createIcon(eid)).size(40, 40);
            cell.addListener(VersusNetService.click(() -> sendReaction(ReactionPayload.KIND_EMOJI, eid)));
            row.add(cell).size(48, 48).pad(4);
        }
        return row;
    }

    private Table buildStickerReactions(Skin skin) {
        Table row = new Table();
        for (final String sid : REACTION_STICKER_IDS) {
            CreatureAssets.PamRef ref = stickerRef(sid);
            Table cell = new Table();
            if (PamAssets.isEnabled() && ref != null) cell.add(new PamActor(ref)).size(48, 48);
            else cell.add(new Label("\u2B50", skin, "medium"));
            cell.addListener(VersusNetService.click(() -> sendReaction(ReactionPayload.KIND_STICKER, sid)));
            row.add(cell).size(56, 56).pad(3);
        }
        return row;
    }

    private void buildReactionBubble(Stage stage) {
        Skin skin = Uimanager.getSkin();
        reactionBubble = new Table();
        reactionBubble.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactionBubble.pad(10);
        reactionBubble.setVisible(false);
        reactionBubbleSender = new Label("", skin, "secondary");
        reactionBubble.add(reactionBubbleSender).left().row();
        reactionBubbleContent = new Table();
        reactionBubble.add(reactionBubbleContent);
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top().right();
        wrapper.add(reactionBubble).padTop(64).padRight(16);
        stage.addActor(wrapper);
    }

    private void buildReactionToast(Stage stage) {
        Skin skin = Uimanager.getSkin();
        reactionToast = new Table();
        reactionToast.setBackground(skin.getDrawable("image_ui_dialog_asset_inner_bkgd_10"));
        reactionToast.pad(8);
        reactionToast.setVisible(false);
        reactionToast.add(new Label("You:", skin, "secondary")).padRight(6);
        reactionToastContent = new Table();
        reactionToast.add(reactionToastContent);
        Table wrapper = new Table();
        wrapper.setFillParent(true);
        wrapper.top();
        wrapper.add(reactionToast).padTop(72);
        stage.addActor(wrapper);
    }

    // ============================================================ reaction UI actions

    void toggleReactionPicker() {
        if (reactionPicker != null) reactionPicker.setVisible(!reactionPicker.isVisible());
    }

    void sendReaction(String kind, String value) {
        ServerApi.sendReaction(kind, value);
        showOwnReactionToast(kind, value);
        if (reactionPicker != null) reactionPicker.setVisible(false);
    }

    void showReactionBubble(String kind, String value, String sender) {
        if (reactionBubble == null) return;
        Skin skin = Uimanager.getSkin();
        reactionBubbleSender.setText(sender + ":");
        reactionBubbleContent.clearChildren();
        if (ReactionPayload.KIND_STICKER.equals(kind)) {
            CreatureAssets.PamRef ref = stickerRef(value);
            if (PamAssets.isEnabled() && ref != null)
                reactionBubbleContent.add(new PamActor(ref)).size(110, 110);
            else reactionBubbleContent.add(new Label("\u2B50", skin, "big")).pad(6);
        } else if (ReactionPayload.KIND_EMOJI.equals(kind)) {
            reactionBubbleContent.add(EmojiTextures.createIcon(value)).size(72, 72).pad(4);
        } else {
            reactionBubbleContent.add(new Label(value, skin, "medium")).pad(6);
        }
        reactionBubble.setVisible(true);
        bubbleSecondsLeft = BUBBLE_SECONDS;
    }

    private void showOwnReactionToast(String kind, String value) {
        if (reactionToast == null) return;
        Skin skin = Uimanager.getSkin();
        reactionToastContent.clearChildren();
        if (ReactionPayload.KIND_EMOJI.equals(kind)) {
            reactionToastContent.add(EmojiTextures.createIcon(value)).size(40, 40);
        } else if (ReactionPayload.KIND_STICKER.equals(kind)) {
            CreatureAssets.PamRef ref = stickerRef(value);
            if (PamAssets.isEnabled() && ref != null)
                reactionToastContent.add(new PamActor(ref)).size(56, 56);
            else reactionToastContent.add(new Label("\u2B50", skin, "big"));
        } else {
            reactionToastContent.add(new Label(value, skin, "medium"));
        }
        reactionToast.setVisible(true);
        toastSecondsLeft = TOAST_SECONDS;
    }

    /** Tick reaction timers. Call once per frame. */
    void tickReactionTimers(float delta) {
        if (bubbleSecondsLeft > 0f) {
            bubbleSecondsLeft -= delta;
            if (bubbleSecondsLeft <= 0f && reactionBubble != null) reactionBubble.setVisible(false);
        }
        if (toastSecondsLeft > 0f) {
            toastSecondsLeft -= delta;
            if (toastSecondsLeft <= 0f && reactionToast != null) reactionToast.setVisible(false);
        }
    }

    private static CreatureAssets.PamRef stickerRef(String id) {
        if ("ZOMBIE".equals(id))     return CreatureAssets.forZombie(ZombieType.DEFAULT);
        if ("PEASHOOTER".equals(id)) return CreatureAssets.forPlant(PlantType.PEASHOOTER);
        if ("SUNFLOWER".equals(id))  return CreatureAssets.forPlant(PlantType.SUNFLOWER);
        return null;
    }

    private static com.badlogic.gdx.scenes.scene2d.utils.ClickListener click(Runnable r) {
        return new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent e, float x, float y) { r.run(); }
        };
    }

    // ============================================================ snapshot send

    void sendSnapshot(IZombieVersus strategy, CurrentGameData gameData) {
        GameSnapshot snapshot = new GameSnapshot();
        snapshot.remainingSeconds = strategy.getRemainingSeconds();
        snapshot.zombieSun        = gameData.getSunAmount();
        snapshot.plantSun         = strategy.getPlantSun();
        snapshot.brains           = strategy.getBrainsEaten().clone();
        populatePlantsSnapshot(snapshot, gameData);
        populateZombiesSnapshot(snapshot, gameData);
        populateProjectilesSnapshot(snapshot, gameData);
        ServerApi.sendGameSnapshot(snapshot);
    }

    private void populatePlantsSnapshot(GameSnapshot snap, CurrentGameData gd) {
        for (Plant p : new ArrayList<>(gd.getPlants())) {
            if (p.getPosition() == null || p.getPlantType() == null) continue;
            GameSnapshot.PlantSnap ps = new GameSnapshot.PlantSnap();
            ps.type  = p.getPlantType().name();
            ps.row   = p.getRow();
            ps.col   = p.getColumn();
            ps.hp    = p.getHp();
            ps.state = p.getState() != null ? p.getState().name() : PlantState.IDLE.name();
            snap.plants.add(ps);
        }
    }

    private void populateZombiesSnapshot(GameSnapshot snap, CurrentGameData gd) {
        for (Zombie z : new ArrayList<>(gd.getZombies())) {
            if (z.getPosition() == null || z.getType() == null) continue;
            GameSnapshot.ZombieSnap zs = new GameSnapshot.ZombieSnap();
            zs.netId   = z.getNetId();
            zs.type    = z.getType().name();
            zs.row     = z.getRow();
            zs.x       = z.getPosition().x;
            zs.hp      = z.getHp();
            zs.maxHp   = z.getFirstHp();
            zs.state   = z.getZombieState() != null ? z.getZombieState().name() : ZombieState.MOVING.name();
            zs.speedX  = z.getSpeed() != null ? z.getSpeed().x : 0f;
            zs.hit     = z.isHit();
            zs.glowing = z.isGlowing();
            for (ArmorType a : z.getArmors())    zs.armors.add(a != null ? a.name() : null);
            for (Integer hp : z.getArmorsHp())   zs.armorsHp.add(hp != null ? hp : 0);
            for (Effect e : z.getEffects())      if (e != null) zs.effects.add(e.getClass().getSimpleName());
            snap.zombies.add(zs);
        }
    }

    private void populateProjectilesSnapshot(GameSnapshot snap, CurrentGameData gd) {
        for (Projectile p : new ArrayList<>(gd.getProjectiles())) {
            if (p.getPosition() == null || p.isDestroyed()) continue;
            GameSnapshot.ProjectileSnap ps = new GameSnapshot.ProjectileSnap();
            ps.netId  = p.getNetId(); ps.row = p.getRow();
            ps.x      = p.getPosition().x; ps.y = p.getPosition().y;
            ps.speedX = p.getSpeed() != null ? p.getSpeed().x : 0f;
            ps.speedY = p.getSpeed() != null ? p.getSpeed().y : 0f;
            ps.state  = p.getProjectileState() != null
                        ? p.getProjectileState().name() : ProjectileState.FLYING.name();
            if (p instanceof PlantProjectile) {
                ps.kind = "PLANT";
                ps.type = ((PlantProjectile) p).getType() != null ? ((PlantProjectile) p).getType().name() : null;
            } else if (p instanceof ZombieProjectile) {
                ps.kind = "ZOMBIE";
                ps.type = ((ZombieProjectile) p).getType() != null ? ((ZombieProjectile) p).getType().name() : null;
            } else continue;
            snap.projectiles.add(ps);
        }
    }

    // ============================================================ snapshot apply

    void applySnapshot(GameSnapshot snap, CurrentGameData gd) {
        firstSnapshotReceived  = true;
        mirrorRemainingSeconds = snap.remainingSeconds;
        mirrorZombieSun        = snap.zombieSun;
        if (snap.brains != null && snap.brains.length == 5) mirrorBrains = snap.brains;
        gd.setSunAmount(snap.zombieSun);
        syncPlants(snap.plants, gd);
        syncZombies(snap.zombies, gd);
        syncProjectiles(snap.projectiles, gd);
    }

    // ============================================================ plant sync

    private void syncPlants(List<GameSnapshot.PlantSnap> wanted, CurrentGameData gd) {
        if (wanted == null) wanted = new ArrayList<GameSnapshot.PlantSnap>();
        for (Plant plant : new ArrayList<>(gd.getPlants())) {
            if (plant.getPosition() == null || plant.getPlantType() == null) continue;
            GameSnapshot.PlantSnap match = findPlantSnap(wanted, plant);
            if (match == null) { gd.unregisterEntity(plant); continue; }
            plant.setHp(match.hp);
            if (match.state != null) { try { plant.setState(PlantState.valueOf(match.state)); } catch (Exception ignored) {} }
        }
        for (GameSnapshot.PlantSnap ps : wanted)
            if (findMirrorPlant(ps.row, ps.col, ps.type, gd) == null) spawnMirrorPlant(ps, gd);
    }

    private GameSnapshot.PlantSnap findPlantSnap(List<GameSnapshot.PlantSnap> list, Plant plant) {
        for (GameSnapshot.PlantSnap ps : list)
            if (ps.row == plant.getRow() && ps.col == plant.getColumn()
                    && plant.getPlantType().name().equals(ps.type)) return ps;
        return null;
    }

    private Plant findMirrorPlant(int row, int col, String type, CurrentGameData gd) {
        for (Plant p : gd.getPlants())
            if (p.getPosition() != null && p.getPlantType() != null
                    && p.getRow() == row && p.getColumn() == col
                    && p.getPlantType().name().equals(type)) return p;
        return null;
    }

    private void spawnMirrorPlant(GameSnapshot.PlantSnap ps, CurrentGameData gd) {
        try {
            Plant plant = new PlantFactory().createNewPlant(PlantType.valueOf(ps.type));
            Tile tile = gd.findTile(ps.row, ps.col);
            if (tile != null) plant.setTile(tile);
            plant.setPosition(new Vector2(ps.col * 100 + 50, ps.row * 100 + 50));
            plant.setHp(ps.hp);
            if (ps.state != null) { try { plant.setState(PlantState.valueOf(ps.state)); } catch (Exception ignored) {} }
            gd.spawnPlant(plant);
        } catch (Exception ignored) {}
    }

    // ============================================================ zombie sync

    private void syncZombies(List<GameSnapshot.ZombieSnap> wanted, CurrentGameData gd) {
        if (wanted == null) wanted = new ArrayList<GameSnapshot.ZombieSnap>();
        Set<Integer> seen = new HashSet<>();
        for (GameSnapshot.ZombieSnap zs : wanted) {
            seen.add(zs.netId);
            Zombie z = findZombieByNetId(zs.netId, gd);
            if (z == null) z = spawnMirrorZombie(zs, gd);
            if (z != null) applyZombieSnap(z, zs);
        }
        for (Zombie z : new ArrayList<>(gd.getZombies()))
            if (!seen.contains(z.getNetId())) gd.unregisterEntity(z);
    }

    private Zombie findZombieByNetId(int netId, CurrentGameData gd) {
        for (Zombie z : gd.getZombies()) if (z.getNetId() == netId) return z;
        return null;
    }

    private Zombie spawnMirrorZombie(GameSnapshot.ZombieSnap zs, CurrentGameData gd) {
        try {
            Zombie z = ZombieFactory.createNewZombie(ZombieType.valueOf(zs.type),
                    gd.findTile(zs.row, Game.TOTAL_COLS - 1));
            z.setNetId(zs.netId);
            if (z.getPosition() != null) { z.getPosition().x = zs.x; z.getPosition().y = zs.row * 100 + 50; }
            else z.setPosition(new Vector2(zs.x, zs.row * 100 + 50));
            z.setRow(zs.row);
            gd.spawnZombie(z);
            return z;
        } catch (Exception ignored) { return null; }
    }

    private void applyZombieSnap(Zombie z, GameSnapshot.ZombieSnap zs) {
        if (z.getPosition() != null) { z.getPosition().x = zs.x; z.getPosition().y = zs.row * 100 + 50; }
        z.setRow(zs.row); z.setHp(zs.hp);
        if (zs.maxHp > 0) z.setMaxHpOverride(zs.maxHp);
        if (zs.state != null) { try { z.setZombieState(ZombieState.valueOf(zs.state)); } catch (Exception ignored) {} }
        if (z.getSpeed() != null) z.getSpeed().x = zs.speedX;
        z.setHitFlashActive(zs.hit); z.setGlowing(zs.glowing);
        z.getArmors().clear();
        if (zs.armors != null) for (String a : zs.armors) { if (a == null) continue; try { z.getArmors().add(ArmorType.valueOf(a)); } catch (Exception ignored) {} }
        z.getArmorsHp().clear();
        if (zs.armorsHp != null) z.getArmorsHp().addAll(zs.armorsHp);
        syncZombieEffects(z, zs.effects);
    }

    private void syncZombieEffects(Zombie z, List<String> wanted) {
        if (wanted == null) wanted = new ArrayList<String>();
        for (Effect e : new ArrayList<>(z.getEffects()))
            if (e != null && !wanted.contains(e.getClass().getSimpleName())) z.removeEffect(e);
        for (String name : wanted) {
            if (name == null || hasZombieEffect(z, name)) continue;
            switch (name) {
                case "Chilled":      z.addEffect(new Chilled(0f));     break;
                case "ZombieFrozen": z.addEffect(new ZombieFrozen());  break;
                case "Butter":       z.addEffect(new Butter(0f));       break;
                case "Poisoned":     z.addEffect(new Poisoned(0f, 0)); break;
                case "Hypnotized":   z.setHypnotized(true);             break;
                default: break;
            }
        }
        if (!wanted.contains("Hypnotized") && z.isHypnotized()) z.setHypnotized(false);
    }

    private boolean hasZombieEffect(Zombie z, String name) {
        for (Effect e : z.getEffects()) if (e != null && e.getClass().getSimpleName().equals(name)) return true;
        return false;
    }

    // ============================================================ projectile sync

    private void syncProjectiles(List<GameSnapshot.ProjectileSnap> wanted, CurrentGameData gd) {
        if (wanted == null) wanted = new ArrayList<GameSnapshot.ProjectileSnap>();
        Set<Integer> seen = new HashSet<>();
        for (GameSnapshot.ProjectileSnap ps : wanted) {
            seen.add(ps.netId);
            Projectile p = findProjectileByNetId(ps.netId, gd);
            if (p == null) p = spawnMirrorProjectile(ps, gd);
            if (p == null) continue;
            if (p.getPosition() != null) { p.getPosition().x = ps.x; p.getPosition().y = ps.y; }
            p.setRow(ps.row);
            if (p.getSpeed() != null) { p.getSpeed().x = ps.speedX; p.getSpeed().y = ps.speedY; }
            if (ProjectileState.IMPACT.name().equals(ps.state) && p.getProjectileState() != ProjectileState.IMPACT)
                p.onHit();
        }
        for (Projectile p : new ArrayList<>(gd.getProjectiles()))
            if (!seen.contains(p.getNetId())) gd.removeProjectile(p);
    }

    private Projectile findProjectileByNetId(int netId, CurrentGameData gd) {
        for (Projectile p : gd.getProjectiles()) if (p.getNetId() == netId) return p;
        return null;
    }

    private Projectile spawnMirrorProjectile(GameSnapshot.ProjectileSnap ps, CurrentGameData gd) {
        try {
            if ("PLANT".equals(ps.kind)) {
                PlantProjectileType type = ps.type != null ? PlantProjectileType.valueOf(ps.type) : PlantProjectileType.PEA;
                int col = Math.max(0, Math.min(Game.TOTAL_COLS - 1, (int) (ps.x / 100f)));
                Tile tile = gd.findTile(ps.row, col);
                if (tile == null) return null;
                PlantProjectile proj = new PlantProjectile(tile, type, 0);
                proj.setNetId(ps.netId);
                if (proj.getPosition() != null) { proj.getPosition().x = ps.x; proj.getPosition().y = ps.y; }
                return proj;
            } else {
                com.workshop.models.gameModels.enums.ZombieProjectileType type = null;
                if (ps.type != null) { try { type = com.workshop.models.gameModels.enums.ZombieProjectileType.valueOf(ps.type); } catch (Exception ignored) {} }
                ZombieProjectile proj = new ZombieProjectile(ps.row, new Vector2(ps.x, ps.y), 0, false, type);
                proj.setNetId(ps.netId);
                return proj;
            }
        } catch (Exception ignored) { return null; }
    }

    // ============================================================ dead reckoning

    void mirrorDeadReckoning(float delta, CurrentGameData gd) {
        float ticks = delta * Game.TICKS_PER_SECOND;
        for (Zombie z : new ArrayList<>(gd.getZombies())) {
            if (z.getPosition() == null || z.getSpeed() == null || z.getZombieState() != ZombieState.MOVING) continue;
            z.getPosition().x += z.getSpeed().x * ticks;
        }
        for (Projectile p : new ArrayList<>(gd.getProjectiles())) {
            if (p.getPosition() == null || p.getSpeed() == null || p.getProjectileState() != ProjectileState.FLYING) continue;
            p.getPosition().x += p.getSpeed().x * ticks;
            p.getPosition().y += p.getSpeed().y * ticks;
        }
    }
}
