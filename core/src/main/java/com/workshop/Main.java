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
import com.workshop.views.*;
//import com.workshop.views.audio.AudioManager;
import com.workshop.views.audio.AudioManager;
import com.workshop.views.audio.ProjectileAudioBridge;
import com.workshop.views.pam.PamAssets;
import com.workshop.views.ui.UiAssets;

public class Main extends Game {
    private static final String PVZ_ASSETS_PATH = "assets/assets";
    // ‫پوشه‌ی PNG های خام UI (همان Exports)؛ کنار assets پروژه بگذارید یا مسیر مطلق بدهید (internal=false).‬
    private static final String PVZ_UI_EXPORTS_PATH = "assets/Exports";

    // آدرس و پورت سرور — برای اجرا روی سیستم دیگر فقط همین دو مقدار عوض می‌شوند
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5050;

    @Override
    public void create() {
        Uimanager.init(this);
        PamAssets.init(PVZ_ASSETS_PATH, true);
        UiAssets.init(PVZ_UI_EXPORTS_PATH, true);

        // صدا: فقط تنظیم اولیه. ۰.۶ ثانیه فید باعث می‌شود عوض شدن موسیقی بین منوها
        // نرم باشد نه قطع‌ووصلِ ناگهانی (اگر فید نمی‌خواهی این خط را حذف کن یا ۰ بگذار)
        AudioManager.setFadeSeconds(0.6f);

        // ناظرِ صوتیِ پروجکتایل‌ها (Observer): فقط همین یک‌بار ثبت می‌شود؛ از این به بعد هر
        // پرتاب/برخوردِ پروجکتایل خودش صدای متناظرش را پخش می‌کند، بدون این‌که مدل (Projectile)
        // چیزی از AudioManager بداند — مدل فقط به ناظرها خبر می‌دهد.
        ProjectileAudioBridge.register();

        // موسیقیِ پس‌زمینه دیگر اینجا (Main) هیچ تصمیمی درباره‌اش گرفته نمی‌شود: هر تعویضِ‬
        // ‫اسکرین از Uimanager.setScreen(...) رد می‌شود که پیشِ‌فرض موسیقیِ منو را پخش می‌کند،‬
        // ‫و خودِ GameView (وقتی واردِ بازی می‌شویم) موسیقیِ بازی را جایگزینش می‌کند.‬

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
                Uimanager.setScreen(new MainMenuView());
            } else {
                loginService.clearStayLoggedIn();
                Uimanager.setScreen(new AuthMenuView());
            }
        }
        else Uimanager.setScreen(new AuthMenuView());
    }


    @Override
    public void render() {
        PamAssets.update();
        // سیستم انتخاب رقیب: پیام‌های پوشِ سرور (دعوت ورودی، نتیجه‌ی دعوت، شکل‌گرفتن مسابقه)
        // باید در هر فریم و در هر منویی خوانده شوند
        com.workshop.views.multiplayer.MultiplayerUi.update();
        // لازمهٔ فیدِ نرمِ موسیقی هنگام عوض شدنِ منو/مرحله؛ اگر صدا زده نشود،
        // AudioManager خودکار به تعویضِ لحظه‌ای برمی‌گردد و صدا هیچ‌وقت قطع نمی‌ماند
        AudioManager.update(Gdx.graphics.getDeltaTime());
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        Uimanager.dispose();
        UiAssets.dispose();
        // آزادسازیِ فایل‌های صوتیِ لود‌شده (libGDX خودش این کار را نمی‌کند)
        AudioManager.dispose();
    }
}
