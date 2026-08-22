package com.workshop.services;

import com.workshop.ObjectDTO.GameSaveDTO;
import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.*;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.net.ServerApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.workshop.models.enums.messages.GameMenuMessages;

/**
 * مدیریت سشن بازیکن — نسخه‌ی شبکه‌ای.
 *
 * تفاوت با نسخه‌ی قبلی: دیگر هیچ فایلی روی دیسک کلاینت خوانده/نوشته نمی‌شود.
 * UserLoader به ماژول سرور منتقل شده و این کلاس به‌جای آن از ServerApi استفاده می‌کند.
 * امضای متدها عمداً مثل قبل مانده تا بقیه‌ی کد (۲۰+ جای پروژه) بدون تغییر کار کند.
 *
 * نکته: همان‌طور که قبل، فقط «پیشرفت بازیکن» ذخیره می‌شود نه اسنپ‌شات زنده‌ی مرحله.
 */
public class PlayerSessionService {

    public static final boolean SNAPSHOT_GAME_SAVES_ENABLED = false;

    /** ساخت کاربر جدید: اول پیش‌فرض‌ها، بعد ثبت روی سرور، بعد برقراری سشن. */
    public Player createNewPlayer(Player player) {
        if (player == null) return null;
        // plant unlocked by default
        player.unlockPlant(PlantType.SUNFLOWER);
        player.unlockPlant(PlantType.PEASHOOTER);

        ServerApi.RegisterResult result = ServerApi.register(PlayerSaveMapper.toDTO(player));
        if (!result.success) {
            System.out.println("[NET] register failed: " + result.error);
            return null;
        }
        return establishSession(PlayerSaveMapper.fromDTO(result.player));
    }

    /**
     * برقراری سشن روی کلاینت بعد از اینکه سرور هویت را تأیید کرد
     * (جایگزین login(username) قدیمی که فایل محلی می‌خواند).
     */
    public Player establishSession(Player player) {
        if (player == null) return null;
        GeneralApp.getInstance().setCurrentPlayer(player);
        new AdventureProgressService().loadAdventureProgressFromPlayer();
        new QuestProgressService().loadQuestProgressFromPlayer(player);
        if (!SNAPSHOT_GAME_SAVES_ENABLED && player.getRamApp() != null) {
            // drop snapshots left over inside old save files
            player.getRamApp().getActiveGameSaves().clear();
        }
        return player;
    }

    /**
     * تنها مسیرِ سیو در بازی: پیشرفتِ بازیکن کامل جمع‌آوری و برای سرور فرستاده می‌شود.
     */
    public String savePlayerProgress() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return GameMenuMessages.NO_LOGGED_IN_PLAYER.getFormatted();
        collectProgress(player);

        boolean saved = ServerApi.saveProgress(PlayerSaveMapper.toDTO(player));
        if (!saved) {
            return "Error: could not reach server; progress is NOT saved!";
        }
        return GameMenuMessages.PROGRESS_SAVED.getFormatted();
    }

    /** جمع‌آوریِ هر چیزی که جزء «پیشرفت بازیکن» است، درست قبل از ذخیره‌سازی. */
    private void collectProgress(Player player) {
        if (player == null) return;

        // 1) chapters: current level, completed levels, unlocked flag, killed-zombie stats
        new AdventureProgressService().saveAdventureProgressToPlayer();

        // 2) quests: progress, completion and already-granted rewards
        new QuestProgressService().saveQuestProgressToPlayer(player);

        // 3) plants/zombies seen in the running level must stay unlocked in the almanac
        CurrentGameData data = GeneralApp.getCurrentGameData();
        if (data != null) unlockSeenObjects(player, data);

        // 4) MioPoint: saving in the middle of a score game must not lose the record
        if (MioPointService.isActive() && MioPointService.getScore() > player.getHighestMewpoint()) {
            player.setHighestMewpoint(MioPointService.getScore());
        }

        // 5) the user requirement: never keep a snapshot of the live game state
        if (!SNAPSHOT_GAME_SAVES_ENABLED && player.getRamApp() != null) {
            player.getRamApp().getActiveGameSaves().clear();
        }
    }

    /** سیوِ خودکار (پایان مرحله، خرید، کالکشن، مینی‌گیم، خروج از برنامه و ...). */
    public void persistCurrentPlayer() {
        savePlayerProgress();
    }

    /** @deprecated سازگاری با فراخوانی‌های قدیمی؛ همان سیوِ پیشرفت است. */
    @Deprecated
    public String saveCurrentGame() {
        return savePlayerProgress();
    }

    public boolean hasSavedGame(Player player, String chapterName, int level) {
        if (!SNAPSHOT_GAME_SAVES_ENABLED) return false;
        return player != null && player.getRamApp().findActiveGameSave(chapterName, level) != null;
    }

    public CurrentGameData loadSavedGame(Player player, String chapterName, int level) {
        if (!SNAPSHOT_GAME_SAVES_ENABLED || player == null) return null;
        GameSaveDTO dto = player.getRamApp().findActiveGameSave(chapterName, level);
        if (dto == null) return null;
        CurrentGameData data = GameSaveService.restore(dto);
        player.getRamApp().setCurrentGame(data.getCurrGame());
        return data;
    }

    public void clearSavedGame(Player player, String chapterName, int level) {
        if (player == null) return;
        if (player.getRamApp() != null) player.getRamApp().removeActiveGameSave(chapterName, level);
        savePlayerProgress();
    }

    /** خروج از حساب: اول سیو روی سرور، بعد اطلاع خروج به سرور، بعد پاک‌کردن سشن محلی. */
    public void saveAndLogout() {
        Player player = GeneralApp.getCurrentPlayer();
        savePlayerProgress();
        if (player != null) {
            ServerApi.logout(player.getUsername());
        }
        GeneralApp.getInstance().setCurrentPlayer(null);
        GeneralApp.getInstance().setCurrentGameData(null);
    }

    /** لیدربورد: لیست همه‌ی کاربران را از سرور می‌گیرد. */
    public List<Player> loadAllPlayers() {
        List<PlayerDTO> dtos = ServerApi.fetchAllPlayers();
        List<Player> players = new ArrayList<>();
        for (PlayerDTO dto : dtos) {
            Player player = PlayerSaveMapper.fromDTO(dto);
            if (player != null) players.add(player);
        }
        players.sort(Comparator.comparing(Player::getUsername, String.CASE_INSENSITIVE_ORDER));
        return players;
    }

    private void unlockSeenObjects(Player player, CurrentGameData data) {
        if (player == null || data == null) return;
        for (Entity entity : data.getCurrentLivingThings()) {
            if (entity instanceof Plant plant) player.unlockPlant(plant.getPlantType());
            else if (entity instanceof Zombie zombie) player.unlockZombie(zombie.getType());
        }
    }
}
