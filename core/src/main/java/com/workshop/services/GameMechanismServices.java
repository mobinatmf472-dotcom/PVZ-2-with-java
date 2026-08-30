package com.workshop.services;

import com.workshop.controllers.GameEngine;
import com.workshop.controllers.menues.GameController;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.messages.GameMenuMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.TileType;

public class GameMechanismServices {

    public void addPlant(Plant plant , Tile tile, CurrentGameData currentGameData){
        tile.addPlant(plant);
        plant.setTile(tile);
        currentGameData.addPlant(plant);
    }

    public boolean tileIsOutOfWorld(Tile tile){
        return tile == null || tile.getCol() >= Game.PLAYABLE_COLS;
    }

    public boolean checkCanPlant(Plant plant, Tile tile){
        if (tile == null || tile.getCol() >= Game.PLAYABLE_COLS) return false;
        if (tile.hasCrater()) return false;
        if (!tile.getZombies().isEmpty()) {
            // Hot Potato may be planted on a tile with frozen zombie(s): it melts their ice
            if (plant.getPlantType() == com.workshop.models.gameModels.enums.PlantType.HOT_POTATO) {
                for (Zombie zombie : tile.getZombies()) {
                    for (Effect effect : zombie.getEffects()) {
                        if (effect instanceof com.workshop.models.gameModels.effects.ZombieFrozen) return true;
                    }
                }
            }
            return false;
        }
        // Grave tiles: only Grave Buster may be planted there (it eats that grave)
        if (tile.hasGrave()) return plant.getPlantType() == com.workshop.models.gameModels.enums.PlantType.GRAVE_BUSTER;
        if (plant.getPlantType() == com.workshop.models.gameModels.enums.PlantType.GRAVE_BUSTER) return false;
        if (tile.hasBarrel()) return false; // barrel tile is not plantable (like grave)
        if (tile.getType() == TileType.WATER) {
            boolean hasLilyPadUnder = false;
            for (Plant tilePlant : tile.getPlants()) {
                if (tilePlant.hasTag(PlantTag.LILY_PAD)) { hasLilyPadUnder = true; break; }
            }
            if (!hasLilyPadUnder && !plant.hasTag(PlantTag.WATER)) return false;
        }
        //water plant can not be planted on dry field
        else if (plant.hasTag(PlantTag.WATER)) return false;
        if (tile.getPlants().isEmpty()) return true;
        if (plant.getPlantType() == com.workshop.models.gameModels.enums.PlantType.HOT_POTATO) {
            for (Plant tilePlant : tile.getPlants()) {
                if (tilePlant.getFrozenEffect() != null) return true; // any ice level counts
            }
        }
        Plant topPlant = tile.getTopPlant();
        if (plant.hasTag(PlantTag.STACK) && plant.hasTag(PlantTag.PEA)
                && topPlant.getPlantType() == plant.getPlantType()) {
            return tile.countPlantsOfType(plant.getPlantType()) < 5;
        }
        if (tile.countPlantsOfType(plant.getPlantType()) > 0) return false;
        //can plant on the other if plant have one of the bellow
        return topPlant.hasTag(PlantTag.CAN_OTHERS_PLANT_ON_THIS)
                || plant.hasTag(PlantTag.CAN_PLANT_ON_OTHERS);
    }

    public void removePlant(Plant plant, Tile tile, CurrentGameData gameData) {
        if (tile != null) tile.removePlant(plant);
        gameData.unregisterEntity(plant);
        // فیکسِ باگ: اگر یک زامبی همین الان مشغولِ خوردنِ همین گیاه بود، با کنده‌شدنِ گیاه باید
        // بلافاصله دست از خوردن بکشد؛ وگرنه به‌طورِ نامرئی به «خوردنِ» گیاهی که دیگر وجود ندارد
        // ادامه می‌داد. همه‌ی زامبی‌ها چک می‌شوند (نه فقط زامبی‌های همان تایل) چون ممکن است tile
        // این‌جا null باشد یا زامبی هنوز کاملاً روی همان تایل ثبت نشده باشد.
        if (gameData != null && gameData.getZombies() != null) {
            for (com.workshop.models.gameModels.entities.zombies.Zombie zombie
                    : new java.util.ArrayList<>(gameData.getZombies())) {
                zombie.forceStopAttackingIfTargeting(plant);
            }
        }
    }

    public float getRemainingCooldownSeconds(float currentSeconds,
                                             float lastPlantedSeconds,
                                             float cooldownDurationSeconds) {
        float elapsedSeconds = currentSeconds - lastPlantedSeconds;
        return Math.max(0f, cooldownDurationSeconds - elapsedSeconds);
    }

    public boolean hasEnoughSun(int currentSun, int sunCost) {
        return currentSun >= sunCost;
    }
    public boolean isCooldownFinished(float currentSeconds,
                                      float lastPlantedSeconds,
                                      float cooldownDurationSeconds) {
        return currentSeconds - lastPlantedSeconds >= cooldownDurationSeconds;
    }

    public String getFormattedTileStatus(Tile tile) {

        StringBuilder sb = new StringBuilder();
        sb.append("Tile Status at (").append(tile.getRow()).append(", ").append(tile.getCol()).append(")\n");
        sb.append("----------------------------\n");
        sb.append("Tile:\n"); // overview
        sb.append("  - Has Sun: ").append(!tile.getSuns().isEmpty() ? "Yes" : "No").append("\n");
        sb.append("  - Plants Count: ").append(tile.getPlants().size()).append("\n");
        sb.append("  - Zombies Count: ").append(tile.getZombies().size()).append("\n\n");

        appendPlantsInfo(sb, tile);
        appendZombiesInfo(sb, tile);

        return sb.toString();
    }

    public String getLawnMowerMark(int row, CurrentGameData currentGameData) {
        if (currentGameData == null || currentGameData.getLawnMovers() == null) return "(?   ) ";
        for (LawnMover mower : currentGameData.getLawnMovers()) {
            if (mower != null && mower.getLine() == row) {
                if (mower.isDestroyed()) return "(X   ) ";
                return mower.isActive() ? "(~M  ) " : "(M   ) ";
            }
        }
        return "(X   ) "; // it got out of range
    }

    public String tryLoadSavedGame(String chapterName, int level, GameController gameController) {
        // 🌟 باگ‌فیکس سیو: منطقِ «ادامه دادنِ اسنپ‌شاتِ مرحله» غیرفعال است
        if (!PlayerSessionService.SNAPSHOT_GAME_SAVES_ENABLED) return "";
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null) return "";
        PlayerSessionService sessionService = new PlayerSessionService();
        if (!sessionService.hasSavedGame(player, chapterName, level)) return "";
        CurrentGameData loaded = sessionService.loadSavedGame(player, chapterName, level);
        if (loaded == null) return "";
        if (loaded.absorbPurchasedPlantFood(player)) {
            sessionService.persistCurrentPlayer();
        }
        refreshCurrentGame(gameController);
        return GameMenuMessages.SAVED_GAME_LOADED_FOR.getFormatted(chapterName, level);
    }

    public float effectiveRechargeSeconds(PlantType type, CurrentGameData currentGameData) {
        if (currentGameData != null && currentGameData.isCooldownsRemoved()) return 0f;
        float seconds = (float) type.getRechargeSeconds();
        Player player = GeneralApp.getCurrentPlayer();
        if (player != null && type.isMint() && player.getPlantLevel(type) >= 3) {
            seconds = Math.max(0f, seconds - 5f); // mint level 3: cooldown -5s
        }
        return seconds;
    }

    public String buildPlantStatusText(PlantType plantType, int currentSun, float currentSeconds,
            CurrentGameData currentGameData) {
        StringBuilder sb = new StringBuilder();
        String typeName = plantType.getPlantName();

        int sunCost = plantType.getSunCost();
        float cooldownDurationSeconds = effectiveRechargeSeconds(plantType, currentGameData); // mint level 3: cooldown -5s
        float lastPlantedSeconds = currentGameData.getLastPlantingTimes().getOrDefault(typeName, -9999.0f);
        boolean hasEnoughSun = hasEnoughSun(currentSun, sunCost);
        boolean isCooldownFinished = isCooldownFinished(currentSeconds, lastPlantedSeconds, cooldownDurationSeconds);
        boolean canPlant = hasEnoughSun && isCooldownFinished;
        float remainingSeconds = getRemainingCooldownSeconds(currentSeconds, lastPlantedSeconds, cooldownDurationSeconds);

        sb.append(typeName).append(":\n");
        sb.append("  - Sun Cost: ").append(sunCost).append("\n");

        if (canPlant) {
            sb.append("  - Status: Ready to plant!\n");
        } else {
            sb.append("  - Status: Not ready (");

            if (!hasEnoughSun) {
                sb.append("Need ").append(sunCost - currentSun).append(" more sun");
                if (!isCooldownFinished) {
                    sb.append(" & ");
                }
            }
            if (!isCooldownFinished) {
                sb.append("Cooldown: ").append(String.format("%.1f", remainingSeconds)).append("s remaining");
            }
            sb.append(")\n");
        }
        sb.append("\n");
        return sb.toString();
    }

    public void refreshCurrentGame(GameController gameController) {
        gameController.setCurrentGameData(GeneralApp.getInstance().getCurrentGameData());
        CurrentGameData currentGameData = gameController.getCurrentGameData();
        if (currentGameData != null && currentGameData.getCurrGame() != null) {
            if (gameController.getGameEngine() == null) gameController
                    .setGameEngine(new GameEngine(currentGameData.getCurrGame()));
            else gameController.getGameEngine().setGame(currentGameData.getCurrGame());
            Player player = GeneralApp.getCurrentPlayer();
            if (player != null) player.getRamApp().setCurrentGame(currentGameData.getCurrGame());
        }
    }

    private void appendPlantsInfo(StringBuilder sb, Tile tile) {
        sb.append("Plants:\n");
        if (tile.getPlants().isEmpty()) { sb.append("  - None\n"); return; }
        for (int index = 0; index < tile.getPlants().size(); index++) {
            Plant plant = tile.getPlants().get(index);
            String name = (plant.getSpect() != null) ? plant.getSpect().getName()
                    : (plant.getPlantType() != null ? plant.getPlantType().getPlantName() : "Unknown Plant");
            String position = "";
            if (tile.getPlants().size() > 1) {
                if (index == 0) position = " (bottom)";
                else if (index == tile.getPlants().size() - 1) position = " (top)";
            }
            sb.append("  ").append(index + 1).append(") ").append(name).append(position).append("\n");
            sb.append("     - HP: ").append(plant.getHp()).append("\n");
            sb.append("     - State: ").append(plant.getState()).append("\n");
            sb.append("     - Sun Cost: ").append(plant.getSunCost()).append("\n");
            if (plant.getEffects() != null && !plant.getEffects().isEmpty())
                sb.append("     - Active Effects: ").append(plant.getEffects().size()).append(" effects applied\n");
        }
        sb.append("\n");
    }
    private void appendZombiesInfo(StringBuilder sb, Tile tile) {
        sb.append("Zombies:\n");
        if (tile.getZombies().isEmpty()) { sb.append("  - None\n"); return; }
        for (int index = 0; index < tile.getZombies().size(); index++) {
            Zombie zombie = tile.getZombies().get(index);
            sb.append("  ").append(index + 1).append(") ").append(zombie.getType()).append("\n");
            sb.append("     - HP: ").append(zombie.getHp()).append("\n");
            sb.append("     - State: ").append(zombie.getZombieState()).append("\n");
            String speed = zombie.getSpeed() != null ? zombie.getSpeed().x + ", " + zombie.getSpeed().y : "0, 0";
            sb.append("     - Speed: ").append(speed).append("\n");
            sb.append("     - DPS: ").append(zombie.getEatDps()).append("\n");
            sb.append("     - Hypnotized: ").append(zombie.isHypnotized() ? "Yes" : "No").append("\n");
            if (zombie.getArmors() != null && !zombie.getArmors().isEmpty())
                sb.append("     - Armor: ").append(zombie.getArmors()).append("\n");
        }
    }
}
