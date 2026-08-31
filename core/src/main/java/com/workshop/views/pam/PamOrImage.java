package com.workshop.views.pam;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.utils.Scaling;
import com.workshop.views.ui.UiAssets;


public final class PamOrImage {

    private PamOrImage() {
    }

    public static Actor of(String pamPath, String clipName, String atlasHint, String imageName) {
        Image still = null;
        if (imageName != null) {
            still = atlasHint != null ? UiAssets.image(atlasHint, imageName) : UiAssets.image(imageName);
        }
        if (still != null) {
            still.setScaling(Scaling.fit);
            still.setTouchable(Touchable.disabled);
        }

        PamActor pam = null;
        if (PamAssets.isEnabled() && pamPath != null) {
            pam = new PamActor(pamPath, clipName);
        }

        if (pam == null) return still;
        if (still == null) return pam;
        return new SwapStack(still, pam);
    }


    public static Actor of(String pamPath, String clipName, String imageName) {
        return of(pamPath, clipName, null, imageName);
    }


    public static Actor stillOf(String pamPath, String clipName, String atlasHint, String imageName) {
        Actor actor = of(pamPath, clipName, atlasHint, imageName);
        freeze(actor);
        return actor;
    }


    private static void freeze(Actor actor) {
        if (actor instanceof PamActor) {
            ((PamActor) actor).setStatic(true);
        } else if (actor instanceof SwapStack) {
            ((SwapStack) actor).pam.setStatic(true);
        }
    }


    private static final class SwapStack extends Stack {

        private final Image still;
        private final PamActor pam;

        SwapStack(Image still, PamActor pam) {
            this.still = still;
            this.pam = pam;
            add(still);
            add(pam);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            still.setVisible(!pam.isPlaying());
        }
    }
}
