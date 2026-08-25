package com.workshop;

import com.badlogic.gdx.Game;
import com.workshop.controllers.menues.LoginMenuController;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.workshop.net.NetworkClient;
import com.workshop.net.ServerApi;
import com.workshop.services.LoginService;
import com.workshop.services.PlayerSessionService;
import com.workshop.views.*;
//import com.workshop.views.audio.AudioManager;
import com.workshop.views.pam.PamAssets;

public class Main extends Game {
    private static final String PVZ_ASSETS_PATH = "assets/assets";

    // آدرس و پورت سرور — برای اجرا روی سیستم دیگر فقط همین دو مقدار عوض می‌شوند
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5050;

    @Override
    public void create() {
        Uimanager.init(this);
        PamAssets.init(PVZ_ASSETS_PATH, true);

        // صدا: فقط تنظیم اولیه. ۰.۶ ثانیه فید باعث می‌شود عوض شدن موسیقی بین منوها
        // نرم باشد نه قطع‌ووصلِ ناگهانی (اگر فید نمی‌خواهی این خط را حذف کن یا ۰ بگذار)
//        AudioManager.setFadeSeconds(0.6f);
        // اگر می‌خواهی موسیقی منو از همان اولِ اجرای بازی پخش شود، این خط را از کامنت دربیاور
        // (اسم فایل پیش‌فرض در AudioManager.MENU_MUSIC تعریف شده است):
        // AudioManager.playMenuMusic();

        // اتصال به سرور (بهترین تلاش؛ اگر سرور روشن نباشد منوها خطای SERVER_UNAVAILABLE نشان می‌دهند)
        NetworkClient.getInstance().connect(SERVER_HOST, SERVER_PORT);

        // ورود خودکار: اعتبارنامه‌ی ذخیره‌شده روی همین دستگاه، احراز هویت از طریق سرور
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
        // سیستم انتخاب رقیب: پیام‌های پوشِ سرور (دعوت ورودی، نتیجه‌ی دعوت، شکل‌گرفتن مسابقه)
        // باید در هر فریم و در هر منویی خوانده شوند
        com.workshop.views.multiplayer.MultiplayerUi.update();
        // لازمهٔ فیدِ نرمِ موسیقی هنگام عوض شدنِ منو/مرحله؛ اگر صدا زده نشود،
        // AudioManager خودکار به تعویضِ لحظه‌ای برمی‌گردد و صدا هیچ‌وقت قطع نمی‌ماند
//        AudioManager.update(Gdx.graphics.getDeltaTime());
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        Uimanager.dispose();
        // آزادسازیِ فایل‌های صوتیِ لود‌شده (libGDX خودش این کار را نمی‌کند)
//        AudioManager.dispose();
        NetworkClient.getInstance().disconnect();
    }
}
