package com.workshop.views.npc;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.workshop.views.Uimanager;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;


public class NpcDialogueView {


    private static final float WORLD_WIDTH = 1600f;
    private static final float WORLD_HEIGHT = 900f;


    private static final float NPC_SIZE = 300f;
    private static final float NPC_SIDE_MARGIN = 10f;
    private static final float NPC_BOTTOM_MARGIN = 0f;


    private static final float PENNY_MANUAL_SCALE = 1.6f;
    private static final float CRAZY_DAVE_MANUAL_SCALE = 1.6f;


    private static final float DIALOGUE_TEXT_WIDTH = 900f;
    private static final float DIALOGUE_TEXT_HEIGHT = 100f;
    private static final float DIALOGUE_TEXT_BOTTOM_MARGIN = 30f;

    private static final float DIALOGUE_TEXT_FONT_SCALE = 0.6f;


    private static final boolean PENNY_FLIP_X = false;
    private static final boolean CRAZY_DAVE_FLIP_X = false;


    private static final Color SPEAKING_TINT = new Color(1f, 1f, 1f, 1f);
    private static final Color SILENT_TINT = new Color(0.45f, 0.45f, 0.45f, 0.8f);

    private final Stage stage;
    private final Group root;
    private final NpcActor pennyActor;
    private final NpcActor crazyDaveActor;
    private final Label pennyPlaceholder;
    private final Label davePlaceholder;
    private final Label textLabel;
    private boolean showing = false;

    public NpcDialogueView(PamPlayer pamPlayer) {
        Skin skin = Uimanager.getSkin();
        stage = new Stage(new FitViewport(WORLD_WIDTH, WORLD_HEIGHT));

        root = new Group();
        root.setSize(WORLD_WIDTH, WORLD_HEIGHT);
        root.setVisible(false);
        stage.addActor(root);


        Table dim = new Table();
        dim.setFillParent(true);
        dim.setBackground(Uimanager.dim());
        root.addActor(dim);


        crazyDaveActor = new NpcActor(pamPlayer,
            NpcDialogues.CRAZY_DAVE_PAM_PATH, NpcDialogues.CRAZY_DAVE_CLIP_NAME, CRAZY_DAVE_FLIP_X,
            CRAZY_DAVE_MANUAL_SCALE);
        crazyDaveActor.setBounds(NPC_SIDE_MARGIN, NPC_BOTTOM_MARGIN, NPC_SIZE, NPC_SIZE);
        root.addActor(crazyDaveActor);

        pennyActor = new NpcActor(pamPlayer,
            NpcDialogues.PENNY_PAM_PATH, NpcDialogues.PENNY_CLIP_NAME, PENNY_FLIP_X, PENNY_MANUAL_SCALE);
        pennyActor.setBounds(WORLD_WIDTH - NPC_SIDE_MARGIN - NPC_SIZE, NPC_BOTTOM_MARGIN, NPC_SIZE, NPC_SIZE);
        root.addActor(pennyActor);


        davePlaceholder = new Label("[Crazy Dave]", skin, "medium_outline");
        davePlaceholder.setAlignment(Align.center);
        davePlaceholder.setBounds(NPC_SIDE_MARGIN, NPC_BOTTOM_MARGIN + NPC_SIZE / 2f - 20f, NPC_SIZE, 40f);
        root.addActor(davePlaceholder);

        pennyPlaceholder = new Label("[Penny]", skin, "medium_outline");
        pennyPlaceholder.setAlignment(Align.center);
        pennyPlaceholder.setBounds(WORLD_WIDTH - NPC_SIDE_MARGIN - NPC_SIZE,
            NPC_BOTTOM_MARGIN + NPC_SIZE / 2f - 20f, NPC_SIZE, 40f);
        root.addActor(pennyPlaceholder);


        textLabel = new Label("", skin, "big_outline");
        textLabel.setWrap(true);
        textLabel.setAlignment(Align.center);
        textLabel.setFontScale(DIALOGUE_TEXT_FONT_SCALE);
        textLabel.setBounds((WORLD_WIDTH - DIALOGUE_TEXT_WIDTH) / 2f, DIALOGUE_TEXT_BOTTOM_MARGIN,
            DIALOGUE_TEXT_WIDTH, DIALOGUE_TEXT_HEIGHT);
        root.addActor(textLabel);
    }


    public void showDialogue() {
        showing = true;
        root.setVisible(true);
    }

    public void hideDialogue() {
        showing = false;
        root.setVisible(false);
    }

    public void setLine(NpcDialogues.Speaker speaker, String text) {
        textLabel.setText(text);
        pennyActor.setColor(speaker == NpcDialogues.Speaker.PENNY ? SPEAKING_TINT : SILENT_TINT);
        crazyDaveActor.setColor(speaker == NpcDialogues.Speaker.CRAZY_DAVE ? SPEAKING_TINT : SILENT_TINT);
    }


    public void render(float delta) {
        if (!showing) return;

        davePlaceholder.setVisible(!crazyDaveActor.hasClip());
        pennyPlaceholder.setVisible(!pennyActor.hasClip());
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }


    private static class NpcActor extends Actor {
        private final PamPlayer player;
        private final String pamPath;
        private final String clipName;
        private final boolean flipX;
        private final float manualScale;

        private ClipRef clip;
        private Rectangle clipBounds;
        private float stateTime = 0f;
        private boolean loadAttempted = false;

        NpcActor(PamPlayer player, String pamPath, String clipName, boolean flipX, float manualScale) {
            this.player = player;
            this.pamPath = pamPath;
            this.clipName = clipName;
            this.flipX = flipX;
            this.manualScale = manualScale;
        }

        boolean hasClip() {
            return clip != null;
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            if (clip == null && !loadAttempted) {
                loadAttempted = true;

                try {
                    if (pamPath != null && !pamPath.isEmpty()) {
                        player.loadSync(pamPath);

                        clip = player.getClip(pamPath, clipName);
                        clipBounds = player.bounds(pamPath, clipName);
                    }
                } catch (Exception e) {
                    System.err.println("[NpcDialogueView] could not load NPC animation '" + pamPath
                        + "' clip '" + clipName + "': " + e.getMessage());
                }
            }
            if (clip != null) {
                stateTime += delta;
            }
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (clip == null) return;

            float cellW = getWidth();
            float cellH = getHeight();


            float scale = 1f;
            if (clipBounds != null && clipBounds.width > 0 && clipBounds.height > 0) {
                float margin = 0.9f;
                scale = Math.min(cellW * margin / clipBounds.width, cellH * margin / clipBounds.height);
            }
            scale *= manualScale;

            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            Matrix4 newTransform = oldTransform.cpy();
            newTransform.translate(getX() + cellW / 2f, getY() + cellH / 2f, 0);
            newTransform.scale(flipX ? -scale : scale, scale, 1f);
            batch.setTransformMatrix(newTransform);

            Color oldColor = batch.getColor().cpy();
            Color tint = getColor();
            batch.setColor(tint.r, tint.g, tint.b, tint.a * parentAlpha);

            player.draw(batch, clip, stateTime, 0, 0, true);

            batch.setColor(oldColor);
            batch.setTransformMatrix(oldTransform);
        }
    }
}
