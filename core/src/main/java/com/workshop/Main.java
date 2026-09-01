package com.workshop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.workshop.net.NetworkClient;
import com.workshop.net.ServerApi;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;
import com.workshop.views.AuthMenuView;
import com.workshop.views.MainMenuView;
import com.workshop.views.Uimanager;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.audio.ProjectileAudioBridge;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;

public class Main extends Game {
    private static final String PVZ_ASSETS_PATH = "assets/assets";

    private static final String PVZ_UI_EXPORTS_PATH = "assets/Exports";


    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5050;

    @Override
    public void create() {
        Uimanager.init(this);
        PamAssets.init(PVZ_ASSETS_PATH, true);
        UiAssets.init(PVZ_UI_EXPORTS_PATH, true);


        AudioManager.setFadeSeconds(0.6f);


        ProjectileAudioBridge.register();


        NetworkClient.getInstance().connect(SERVER_HOST, SERVER_PORT);


        LoginService loginService = new LoginService();
        String stayLoggedInUsername = loginService.getStayLoggedInUsername();
        String stayLoggedInPassword = loginService.getStayLoggedInPassword();

        if (stayLoggedInUsername != null && stayLoggedInPassword != null
            && !stayLoggedInUsername.isBlank() && ServerApi.isConnected()) {
            ServerApi.LoginResult result = ServerApi.login(stayLoggedInUsername, stayLoggedInPassword);
            if (result.success) {
                Player player = PlayerSaveMapper.fromDTO(result.player);
                new PlayerSessionService().establishSession(player);
                LoginMenuController.handleAutoLogin(player);
                Uimanager.setScreen(new MainMenuView());
            } else {
                loginService.clearStayLoggedIn();
                Uimanager.setScreen(new AuthMenuView());
            }
        } else Uimanager.setScreen(new AuthMenuView());
    }


    @Override
    public void render() {
        PamAssets.update();


        com.workshop.views.multiplayer.MultiplayerUi.update();


        AudioManager.update(Gdx.graphics.getDeltaTime());
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        Uimanager.dispose();
        UiAssets.dispose();

        AudioManager.dispose();
    }
}
