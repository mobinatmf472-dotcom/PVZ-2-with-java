package com.workshop.services;

import com.workshop.ObjectDTO.GameSaveDTO;
import com.workshop.dataBase.UserLoader;
import com.workshop.models.*;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantType;

import java.util.List;
import com.workshop.models.enums.messages.GameMenuMessages;

/**
 * 🌟 باگ‌فیکس سیو (درخواست کاربر):
 * هر جا دکمه‌ی Save زده می‌شود یا سیوِ خودکار اتفاق می‌افتد، فقط و فقط «پیشرفت بازیکن»
 * ذخیره می‌شود: کوئست‌ها، گیاه/زامبیِ آنلاک‌شده، سکه و الماس، چپتر و لول، مینی‌گیم‌ها، میوپوینت،
 * آمارها و تنظیمات. دیگر هیچ اسنپ‌شاتی از وضعیتِ زنده‌ی مرحله (گیاهِ کاشته‌شده، زامبی،
 * خورشید، موج و ...) ذخیره نمی‌شود، پس مرحله همیشه از اول شروع می‌شود.
 */
public class PlayerSessionService {

    /**
     * کلیدِ مرکزی منطقِ «اسنپ‌شات گرفتن از وسطِ بازی». عمدا false است، پس:
     *  - هیچ اسنپ‌شاتی در فایل سیو نوشته نمی‌شود
     *  - هیچ مرحله‌ای از وسط ادامه داده نمی‌شود
     * اگر روزی خواستید این قابلیت برگردد، کافی است همین مقدار true شود.
     */
    public static final boolean SNAPSHOT_GAME_SAVES_ENABLED = false;

    private final UserLoader userLoader = new UserLoader();

    public Player createNewPlayer(Player player) {
        if (player == null) return null;
        // plant unlocked by default
        player.unlockPlant(PlantType.SUNFLOWER);
        player.unlockPlant(PlantType.PEASHOOTER);

        userLoader.savePlayer(player);
        GeneralApp.getInstance().setCurrentPlayer(player);
        // a brand new player must start from zero, not with the previous player progress of this run
        new AdventureProgressService().loadAdventureProgressFromPlayer();
        new QuestProgressService().loadQuestProgressFromPlayer(player);
        return player;
    }

    public Player login(String username) {
        Player player = userLoader.loadPlayer(username);
        if (player != null) {
            GeneralApp.getInstance().setCurrentPlayer(player);
            new AdventureProgressService().loadAdventureProgressFromPlayer();
            // 🌟 باگ‌فیکس سیو: پیشرفتِ کوئست‌ها هم باید بازگردانده شود
            new QuestProgressService().loadQuestProgressFromPlayer(player);
            if (!SNAPSHOT_GAME_SAVES_ENABLED && player.getRamApp() != null) {
                // drop snapshots left over inside old save files
                player.getRamApp().getActiveGameSaves().clear();
            }
        }
        return player;
    }

    /**
     * تنها مسیرِ سیو در بازی: پیشرفتِ بازیکن را کامل و دقیق ذخیره می‌کند.
     * قبل از نوشتن روی دیسک، داده‌هایی که فقط در حافطه‌ی مدیرهای سینگلتون هستند
     * (چپترها، کوئست‌ها، میوپوینت و ...) داخلِ مدلِ Player سینک می‌شوند.
     */
    public String savePlayerProgress() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return GameMenuMessages.NO_LOGGED_IN_PLAYER.getFormatted();
        collectProgress(player);
        userLoader.savePlayer(player);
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

    /**
     * سیوِ خودکار (پایان مرحله، خرید، کالکشن، مینی‌گیم، خروج از برنامه و ...).
     * دقیقا همان سیوِ پیشرفتِ بازیکن است تا همه‌جا یک منطق داشته باشیم.
     */
    public void persistCurrentPlayer() {
        savePlayerProgress();
    }

    /**
     * @deprecated منطقِ اسنپ‌شات گرفتن دیگر استفاده نمی‌شود؛ این متد فقط برای سازگاری با
     *             فراخوانی‌های قدیمی مانده و فقط پیشرفتِ بازیکن را سیو می‌کند.
     */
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
        if (player == GeneralApp.getCurrentPlayer()) savePlayerProgress();
        else userLoader.savePlayer(player);
    }

    public void saveAndLogout() {
        // only the player progress is saved before logging out
        savePlayerProgress();
        GeneralApp.getInstance().setCurrentPlayer(null);
        GeneralApp.getInstance().setCurrentGameData(null);
    }

    public List<Player> loadAllPlayers() { return userLoader.loadAllPlayers(); }

    private void unlockSeenObjects(Player player, CurrentGameData data) {
        if (player == null || data == null) return;
        for (Entity entity : data.getCurrentLivingThings()) {
            if (entity instanceof Plant plant) player.unlockPlant(plant.getPlantType());
            else if (entity instanceof Zombie zombie) player.unlockZombie(zombie.getType());
        }
    }
}
