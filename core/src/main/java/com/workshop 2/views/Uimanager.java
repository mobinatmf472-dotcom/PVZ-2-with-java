package com.workshop.views;


import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.workshop.Main;
import com.workshop.models.Game;

public class Uimanager {
    private static Main main;
    private static Game[] loadedGames = new Game[4];
    public static Skin skin;

    public static void init (Main main) {
        Uimanager.main = main;
    }

    public static void setScreen (Screen screen) {
        main.setScreen(screen);
    }

    public static void dispose() {
        if (skin != null) {
            skin.dispose();
        }
    }
}
