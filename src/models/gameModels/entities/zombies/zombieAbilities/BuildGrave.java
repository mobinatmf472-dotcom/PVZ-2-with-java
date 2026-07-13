package models.gameModels.entities.zombies.zombieAbilities;

import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Grave;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

import java.util.concurrent.ThreadLocalRandom;

/**
 * ساخت قبر توسط Tomb Raiser:
 * روی خانه‌های خالیِ تصادفی (بدون گیاه، زامبی یا قبر قبلی) قبر می‌سازد.
 */
public class BuildGrave implements ZombieAbility {

    private static final int GRAVES_TO_BUILD = 2;
    private static final int CAST_DURATION_TICKS = 20;
    private static final int COOLDOWN_TICKS = 50;
    private static final int MAX_TRIES = 40;

    private final Zombie self;
    private boolean isCasting = false;
    private int castCounter = 0;
    private int lastCastTick = -COOLDOWN_TICKS;

    public BuildGrave(Zombie self) {
        this.self = self;
    }

    private void buildGraves() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        Tile[][] gamePlay = gameData.getGamePlay();
        int built = 0;
        int tries = 0;

        while (built < GRAVES_TO_BUILD && tries < MAX_TRIES) {
            tries++;
            // محدوده درست زمین: row از 0 تا 4 و col از 0 تا 8 (ایندکس به شکل [row][col])
            // 🌟 ستون آخر (ایندکس 9) فرضی و فقط جای ورود زامبی‌هاست؛ قبر فقط در ستون‌های واقعی ساخته می‌شود
            int row = ThreadLocalRandom.current().nextInt(0, gamePlay.length);
            int col = ThreadLocalRandom.current().nextInt(0, Game.PLAYABLE_COLS);

            Tile currentTile = gamePlay[row][col];
            if (currentTile == null || currentTile.hasGrave()) continue;
            if (!currentTile.getPlants().isEmpty() || !currentTile.getZombies().isEmpty()) continue;

            // 🌟 معماری جدید: تایل عوض نمی‌شود، فقط قبر روی همان تایل گذاشته می‌شود
            currentTile.setGrave(new Grave());
            built++;
        }
    }

    @Override
    public void update() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        int currentTick = gameData.getElapsedTick();

        if (!isCasting) {
            if (currentTick - lastCastTick >= COOLDOWN_TICKS) {
                isCasting = true;
                castCounter = 0;
                lastCastTick = currentTick;
            }
            return;
        }

        castCounter++;
        if (castCounter >= CAST_DURATION_TICKS) {
            buildGraves();
            isCasting = false;
            castCounter = 0;
        }
    }
}
