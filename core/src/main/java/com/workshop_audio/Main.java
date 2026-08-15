package com.workshop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.models.Player;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;
import com.workshop.views.*;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.pam.PamAssets;

public class Main extends Game {
    private static final String PVZ_ASSETS_PATH = "assets/assets";

    @Override
    public void create() {
        Uimanager.init(this);
        PamAssets.init(PVZ_ASSETS_PATH, true);

        // صدا: فقط تنظیم اولیه. ۰.۶ ثانیه فید باعث می‌شود عوض شدن موسیقی بین منوها
        // نرم باشد نه قطع‌ووصلِ ناگهانی (اگر فید نمی‌خواهی این خط را حذف کن یا ۰ بگذار)
        AudioManager.setFadeSeconds(0.6f);
        // اگر می‌خواهی موسیقی منو از همان اولِ اجرای بازی پخش شود، این خط را از کامنت دربیاور
        // (اسم فایل پیش‌فرض در AudioManager.MENU_MUSIC تعریف شده است):
        // AudioManager.playMenuMusic();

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
        // لازمهٔ فیدِ نرمِ موسیقی هنگام عوض شدنِ منو/مرحله؛ اگر صدا زده نشود،
        // AudioManager خودکار به تعویضِ لحظه‌ای برمی‌گردد و صدا هیچ‌وقت قطع نمی‌ماند
        AudioManager.update(Gdx.graphics.getDeltaTime());
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        Uimanager.dispose();
        // آزادسازیِ فایل‌های صوتیِ لود‌شده (libGDX خودش این کار را نمی‌کند)
        AudioManager.dispose();
    }
}
