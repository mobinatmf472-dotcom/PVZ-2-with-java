package com.workshop.models.enums;

import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.LawnMover;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.PlantCategory;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.quests.Quest;
import com.workshop.models.quests.QuestVariable;

import java.util.List;

import java.util.List;

public enum QuestCondition {

    DAILY_SUN_COLLECTOR("Collect {n} sun during one day") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.SUN_COLLECTED) return "";
            Integer amount = as(payload, Integer.class);
            return (amount == null || amount <= 0) ? "" : quest.addProgress(amount);
        }
    },

    CHAPTER_HUNTER("Defeat 50 zombies from chapter '{c}'") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            Chapter chapter = currentChapter();
            QuestVariable questVariable = quest.getVariable();
            if (chapter == null || questVariable == null || chapter.getChapterName() == null) return "";
            return chapter.getChapterName().equalsIgnoreCase(questVariable.getChapterName()) ? quest
                    .addProgress(1) : "";
        }
    },

    PLANT_SPECIALIST("Kill 10 zombies using only '{p}'") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {

            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null || questVariable.getPlantType() == null) return "";
            if (!onlyOffensivePlant(data.getPlantedPlantTypes(), questVariable.getPlantType())) return "";
            return quest.syncProgress(plantKills(data));
        }
    },

    ONLY_CACTUS("Kill 10 zombies using only Cactus") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {

            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            CurrentGameData data = gameData();
            if (data == null) return "";
            if (!onlyOffensivePlant(data.getPlantedPlantTypes(), PlantType.CACTUS)) return "";
            return quest.syncProgress(plantKills(data));
        }
    },

    ECONOMIC_DEFENDER("Win a level without losing more than {n} plants") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null) return "";
            return data.getPlantsLostCount() <= questVariable.getNumber() ? quest.markCompleted() : "";
        }
    },

    DEFENSE_MASTER("Finish a level with exactly zero sun") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            return (data != null && data.getSunAmount() == 0) ? quest.markCompleted() : "";
        }
    },

    FAST_KILLER("Kill 10 zombies within 30 seconds of the first wave") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            CurrentGameData data = gameData();
            if (data == null) return "";

            float waveStart = data.getFirstWaveStartTime();
            if (waveStart < 0) return "";
            float sinceWave = data.getElapsedTime() - waveStart;
            return (sinceWave >= 0 && sinceWave <= FAST_KILL_WINDOW_SECONDS) ? quest.addProgress(1) : "";
        }
    },

    DEMOLITION_PRO("Use 3 explosive plants in a single level") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            if (data == null) return "";
            return countFamilyPlantings(data.getPlantedPlantTypes(), PlantCategory.EXPLOSIVE) >= 3
                    ? quest.markCompleted() : "";
        }
    },

    SYMMETRY("The garden must be symmetric at the end of the level") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            return (data != null && isGardenSymmetric(data)) ? quest.markCompleted() : "";
        }
    },

    FAMILY_KILLER("Kill zombies only with plants of the '{f}' family") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null || questVariable.getFamily() == null) return "";
            return (data.getKilledZombies() > 0
                    && onlyOffensiveOfFamily(data.getPlantedPlantTypes(), questVariable.getFamily()))
                    ? quest.markCompleted() : "";
        }
    },

    BLOOM_IN_LIMITS("Win the level without using any plant of the '{f}' family") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null || questVariable.getFamily() == null) return "";
            return countFamilyPlantings(data.getPlantedPlantTypes(), questVariable.getFamily()) == 0
                    ? quest.markCompleted() : "";
        }
    },

    NIGHT_OR_DAY("Finish a day level using only night plants (mushrooms)") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            Game game = as(payload, Game.class);
            if (data == null) return "";

            return (isDayLevel(game) && onlyMushrooms(data.getPlantedPlantTypes())) ? quest.markCompleted() : "";
        }
    },

    WIN_STREAK("Win 5 levels in a row on the highest difficulty") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event == QuestEvent.LEVEL_LOST) {
                if (!quest.isCompleted()) quest.reset();
                return "";
            }
            if (event != QuestEvent.LEVEL_WON) return "";

            if (currentHardness() >= MAX_HARDNESS) return quest.addProgress(1);
            if (!quest.isCompleted()) quest.reset();
            return "";
        }
    },

    ALMOST_WINNER("Kill 10 zombies in the first column of a row that has no lawn mower") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            CurrentGameData data = gameData();
            Zombie zombie = as(payload, Zombie.class);
            if (data == null || zombie == null || zombie.getColumn() > 0) return "";
            LawnMover rowMover = null;
            for (LawnMover mover : data.getLawnMovers()) {
                if (mover.getLine() == zombie.getRow()) { rowMover = mover; break; }
            }
            if (rowMover != null && !rowMover.isDestroyed()) return "";
            data.increaseZombiesKilledInFirstColumn();
            return quest.addProgress(1);
        }
    },

    NO_SYMMETRY("Win while the garden has no symmetry (except the middle row)") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();

            return (data != null && isGardenFullyAsymmetric(data)) ? quest.markCompleted() : "";
        }
    },

    CLOUDY_DAY("Win a level with only 3 sun-producer plants") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            if (data == null) return "";
            return countFamilyPlantings(data.getPlantedPlantTypes(), PlantCategory.SUN_PRODUCER) <= 3
                    ? quest.markCompleted() : "";
        }
    },

    EMPTY_COLUMN("Win a level without planting anything in column {n}") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null) return "";
            return !data.getPlantedCols().contains(questVariable.getNumber() - 1) ? quest.markCompleted() : "";
        }
    },

    EMPTY_ROW("Win a level without planting anything in row {n}") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null) return "";
            return !data.getPlantedRows().contains(questVariable.getNumber() - 1) ? quest.markCompleted() : "";
        }
    },

    EMPTY_CROSS("Win a level while column and row {n} are both empty") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable questVariable = quest.getVariable();
            if (data == null || questVariable == null) return "";
            return (!data.getPlantedCols().contains(questVariable.getNumber() - 1)
                    && !data.getPlantedRows().contains(questVariable.getNumber() - 1)) ? quest.markCompleted() : "";
        }
    },

    LAWN_MOWER_MASTER("Kill at least {n} zombies with lawn mowers") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            return event == QuestEvent.LAWN_MOWER_KILL ? quest.addProgress(1) : "";
        }
    };

    private static final float FAST_KILL_WINDOW_SECONDS = 30.0f;

    private static final int MAX_HARDNESS = 5;

    private final String template;

    QuestCondition(String template) {
        this.template = template;
    }

    public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
        return "";
    }

    public String describe(QuestVariable questVariable) {
        String text = template;
        if (questVariable != null) {
            text = text.replace("{n}", String.valueOf(questVariable.getNumber()));
            if (questVariable.getPlantType() != null) text = text.replace("{p}",
                    questVariable.getPlantType().getPlantName());
            if (questVariable.getFamily() != null) text = text.replace("{f}", questVariable.getFamily().name());
            if (questVariable.getChapterName() != null) text = text.replace("{c}", questVariable.getChapterName());
        }
        return text;
    }

    private static <R> R as(Object payload, Class<R> type) {
        return type.isInstance(payload) ? type.cast(payload) : null;
    }

    private static CurrentGameData gameData() {
        return CurrentGameData.getCurrentGameData();
    }

    private static Chapter currentChapter() {
        try {
            return AdventureManager.getInstance().getCurrentChapter();
        } catch (Exception exception) {
            return null;
        }
    }

    private static int currentHardness() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return 3;
        return player.getRamApp().getHardness();
    }

    private static boolean isDayLevel(Game game) {
        return game == null || game.getSpecialLevelType() != SpecialLevelType.NIGHT_OPS;
    }

    private static int plantKills(CurrentGameData data) {
        return Math.max(0, data.getKilledZombies() - data.getZombiesKilledWithLawnMover());
    }

    private static boolean isOffensive(PlantType plantType) {
        PlantCategory plantCategory = plantType.getFamily();
        return plantCategory == PlantCategory.SHOOTER || plantCategory == PlantCategory.LOBBER
                || plantCategory == PlantCategory.EXPLOSIVE || plantCategory == PlantCategory.MELEE
                || plantCategory == PlantCategory.HOMING || plantCategory == PlantCategory.STRIKE_THROUGH;
    }

    private static boolean onlyOffensiveOfFamily(List<PlantType> planted, PlantCategory family) {
        boolean hasAny = false;
        for (PlantType plantType : planted) {
            if (!isOffensive(plantType)) continue;
            if (plantType.getFamily() != family) return false;
            hasAny = true;
        }
        return hasAny;
    }

    private static boolean onlyOffensivePlant(List<PlantType> planted, PlantType target) {
        boolean hasTarget = false;
        for (PlantType plantType : planted) {
            if (plantType == target) { hasTarget = true; continue; }
            if (isOffensive(plantType)) return false;
        }
        return hasTarget;
    }

    private static int countFamilyPlantings(List<PlantType> planted, PlantCategory family) {
        int count = 0;
        for (PlantType plantType : planted) if (plantType.getFamily() == family) count++;
        return count;
    }

    private static boolean onlyMushrooms(List<PlantType> planted) {
        if (planted.isEmpty()) return false;
        for (PlantType plantType : planted) {
            if (!plantType.getTags().contains(PlantTag.SHOORM)) return false;
        }
        return true;
    }

    private static boolean isGardenSymmetric(CurrentGameData data) {
        Tile[][] grid = data.getGamePlay();
        int rows = grid.length;
        for (int index = 0; index < rows / 2; index++) {
            for (int innerIndex = 0; innerIndex < grid[index].length; innerIndex++) {
                if (plantTypeAt(grid[index][innerIndex]) != plantTypeAt(grid[rows - 1 - index][innerIndex]))
                return false;
            }
        }
        return true;
    }

    private static boolean isGardenFullyAsymmetric(CurrentGameData data) {
        Tile[][] grid = data.getGamePlay();
        int rows = grid.length;
        boolean hasPlantedColumn = false;
        for (int innerIndex = 0; innerIndex < grid[0].length; innerIndex++) {
            boolean columnHasPlant = false;
            boolean columnSymmetric = true;
            for (int index = 0; index < rows / 2; index++) {
                PlantType top = plantTypeAt(grid[index][innerIndex]);
                PlantType bottom = plantTypeAt(grid[rows - 1 - index][innerIndex]);
                if (top != null || bottom != null) columnHasPlant = true;
                if (top != bottom) columnSymmetric = false;
            }
            if (!columnHasPlant) continue;
            hasPlantedColumn = true;
            if (columnSymmetric) return false;
        }
        return hasPlantedColumn;
    }

    private static PlantType plantTypeAt(Tile tile) {
        if (tile == null || tile.getPlant() == null) return null;
        return tile.getPlant().getPlantType();
    }
}
