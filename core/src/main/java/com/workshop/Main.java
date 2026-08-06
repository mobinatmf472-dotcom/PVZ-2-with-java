package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.views.AppView;
import com.workshop.views.CollectionMenuView;
import com.workshop.views.GreenHouseMenuView;
import com.workshop.views.ShopMenuView;

public class Main extends Game {

    @Override
    public void create() {
        Player mockPlayer = new Player("username", "passwordHash", "nickname", "email", "gender"); // پارامترها بر اساس کلاس Player شما
        GeneralApp generalApp = GeneralApp.getInstance();
        // در صورت نیاز گلدان‌های اولیه را برای mockPlayer بسازید
        generalApp.setCurrentPlayer(mockPlayer);
        setScreen(new GreenHouseMenuView());
    }


    @Override
    public void render() {
        super.render();
    }
}
