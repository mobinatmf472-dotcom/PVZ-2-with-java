package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.Player;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;
import com.workshop.views.*;
import com.workshop.views.pam.PamAssets;

public class Main extends Game {
    private static final String PVZ_ASSETS_PATH = "assets/assets";

    @Override
    public void create() {
        Uimanager.init(this);
        PamAssets.init(PVZ_ASSETS_PATH, true);

        LoginService loginService = new LoginService();
        String stayLoggedInUsername = loginService.getStayLoggedInPlayername();

        if (stayLoggedInUsername != null && !stayLoggedInUsername.isBlank()) {
            Player player = new PlayerSessionService()
                .login(stayLoggedInUsername);
            if (player != null) {
                LoginMenuController.handleAutoLogin(player);
                setScreen(new MainMenuView());
            } else {
                loginService.clearStayLoggedIn();
                setScreen(new AuthMenuView());
            }
        }
        else setScreen(new AuthMenuView());
    }


    @Override
    public void render() {
        PamAssets.update();
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        Uimanager.dispose();
    }
}
