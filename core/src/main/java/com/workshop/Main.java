package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.views.*;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new LoginMenuView());
    }


    @Override
    public void render() {
        super.render();
    }
}
