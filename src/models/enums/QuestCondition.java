package models.enums;

import models.gameChapters.AdventureManager;
import models.gameChapters.Chapter;
import models.Game;
import models.GeneralApp;
import models.Player;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.LawnMover;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.PlantCategory;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;
import models.quests.Quest;
import models.quests.QuestVariable;

import java.util.List;

/**
 * شرط تکمیل هر کوئست - یک ثابت به ازای هر ردیف جدول quests.xlsx.
 * منطق پیشرفت هر شرط به صورت polymorphic داخل خود ثابت اینام است:
 * هر ثابت متد جنریک onEvent را override می‌کند (بدون هیچ switch-case در سرویس‌ها).
 */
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
            QuestVariable v = quest.getVariable();
            if (chapter == null || v == null || chapter.getChapterName() == null) return "";
            return chapter.getChapterName().equalsIgnoreCase(v.getChapterName()) ? quest.addProgress(1) : "";
        }
    },

    PLANT_SPECIALIST("Kill 10 zombies using only '{p}'") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            // mid-game quest: completes during the game, not on level win
            if (event != QuestEvent.ZOMBIE_KILLED) return "";
            CurrentGameData data = gameData();
            QuestVariable v = quest.getVariable();
            if (data == null || v == null || v.getPlantType() == null) return "";
            if (!onlyOffensivePlant(data.getPlantedPlantTypes(), v.getPlantType())) return "";
            return quest.syncProgress(plantKills(data));
        }
    },

    ONLY_CACTUS("Kill 10 zombies using only Cactus") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            // mid-game quest: completes during the game, not on level win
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
            QuestVariable v = quest.getVariable();
            if (data == null || v == null) return "";
            return data.getPlantsLostCount() <= v.getNumber() ? quest.markCompleted() : "";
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
            // the 30s window starts at the recorded first-wave start tick (not at tick 0)
            int waveStart = data.getFirstWaveStartTick();
            if (waveStart < 0) return "";
            int sinceWave = data.getElapsedTick() - waveStart;
            return (sinceWave >= 0 && sinceWave <= FAST_KILL_WINDOW_TICKS) ? quest.addProgress(1) : "";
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
            QuestVariable v = quest.getVariable();
            if (data == null || v == null || v.getFamily() == null) return "";
            return (data.getKilledZombies() > 0 && onlyOffensiveOfFamily(data.getPlantedPlantTypes(), v.getFamily()))
                    ? quest.markCompleted() : "";
        }
    },

    BLOOM_IN_LIMITS("Win the level without using any plant of the '{f}' family") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable v = quest.getVariable();
            if (data == null || v == null || v.getFamily() == null) return "";
            return countFamilyPlantings(data.getPlantedPlantTypes(), v.getFamily()) == 0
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
            // روز/شب مثل منوها از SpecialLevelType خوانده می‌شود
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
            // سختی در RamApp است و منوی تنظیمات تغییرش می‌دهد؛ فقط برد با بیشترین سختی می‌شمرد
            if (currentHardness() >= MAX_HARDNESS) return quest.addProgress(1);
            if (!quest.isCompleted()) quest.reset(); // برد با سختی کمتر زنجیره را می‌شکند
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
            // NOT simply !isGardenSymmetric: NO column may be mirror-symmetric (middle row excluded)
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
            QuestVariable v = quest.getVariable();
            if (data == null || v == null) return "";
            return !data.getPlantedCols().contains(v.getNumber() - 1) ? quest.markCompleted() : "";
        }
    },

    EMPTY_ROW("Win a level without planting anything in row {n}") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable v = quest.getVariable();
            if (data == null || v == null) return "";
            return !data.getPlantedRows().contains(v.getNumber() - 1) ? quest.markCompleted() : "";
        }
    },

    EMPTY_CROSS("Win a level while column and row {n} are both empty") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            if (event != QuestEvent.LEVEL_WON) return "";
            CurrentGameData data = gameData();
            QuestVariable v = quest.getVariable();
            if (data == null || v == null) return "";
            return (!data.getPlantedCols().contains(v.getNumber() - 1)
                    && !data.getPlantedRows().contains(v.getNumber() - 1)) ? quest.markCompleted() : "";
        }
    },

    LAWN_MOWER_MASTER("Kill at least {n} zombies with lawn mowers") {
        @Override
        public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
            return event == QuestEvent.LAWN_MOWER_KILL ? quest.addProgress(1) : "";
        }
    };

    /** ۳۰ ثانیه × ۱۰ تیک بر ثانیه */
    private static final int FAST_KILL_WINDOW_TICKS = 300;

    /** بیشترین درجه سختی قابل انتخاب در منوی تنظیمات */
    private static final int MAX_HARDNESS = 5;

    private final String template;

    QuestCondition(String template) {
        this.template = template;
    }

    /**
     * هندل جنریک رویدادها؛ هر ثابت منطق خودش را override می‌کند.
     * خروجی: پیام کامل شدن کوئست (یا رشته خالی)
     */
    public <T> String onEvent(Quest quest, QuestEvent event, T payload) {
        return "";
    }

    /** توضیح شرط با جایگذاری متغیرهای کوئست */
    public String describe(QuestVariable v) {
        String s = template;
        if (v != null) {
            s = s.replace("{n}", String.valueOf(v.getNumber()));
            if (v.getPlantType() != null) s = s.replace("{p}", v.getPlantType().getPlantName());
            if (v.getFamily() != null) s = s.replace("{f}", v.getFamily().name());
            if (v.getChapterName() != null) s = s.replace("{c}", v.getChapterName());
        }
        return s;
    }

    // ================== کمکی‌های مشترک شرط‌ها ==================

    /** تبدیل جنریک و امن payload به نوع مورد انتظار رویداد */
    private static <R> R as(Object payload, Class<R> type) {
        return type.isInstance(payload) ? type.cast(payload) : null;
    }

    private static CurrentGameData gameData() {
        return CurrentGameData.getCurrentGameData();
    }

    private static Chapter currentChapter() {
        try {
            return AdventureManager.getInstance().getCurrentChapter();
        } catch (Exception e) {
            return null;
        }
    }

    /** سختی فعلی از RamApp بازیکن (همان مقداری که منوی تنظیمات تغییر می‌دهد) */
    private static int currentHardness() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return 3;
        return player.getRamApp().getHardness();
    }

    /** مرحله «روز» = مرحله‌ای که شب عملیات (NIGHT_OPS) نیست */
    private static boolean isDayLevel(Game game) {
        return game == null || game.getSpecialLevelType() != SpecialLevelType.NIGHT_OPS;
    }

    /** کشتارهای گیاهان = کل کشتار منهای کشتار چمن‌زن */
    private static int plantKills(CurrentGameData data) {
        return Math.max(0, data.getKilledZombies() - data.getZombiesKilledWithLawnMover());
    }

    private static boolean isOffensive(PlantType p) {
        PlantCategory f = p.getFamily();
        return f == PlantCategory.SHOOTER || f == PlantCategory.LOBBER
                || f == PlantCategory.EXPLOSIVE || f == PlantCategory.MELEE
                || f == PlantCategory.HOMING || f == PlantCategory.STRIKE_THROUGH;
    }

    private static boolean onlyOffensiveOfFamily(List<PlantType> planted, PlantCategory family) {
        boolean hasAny = false;
        for (PlantType p : planted) {
            if (!isOffensive(p)) continue;
            if (p.getFamily() != family) return false;
            hasAny = true;
        }
        return hasAny;
    }

    private static boolean onlyOffensivePlant(List<PlantType> planted, PlantType target) {
        boolean hasTarget = false;
        for (PlantType p : planted) {
            if (p == target) { hasTarget = true; continue; }
            if (isOffensive(p)) return false;
        }
        return hasTarget;
    }

    private static int countFamilyPlantings(List<PlantType> planted, PlantCategory family) {
        int count = 0;
        for (PlantType p : planted) if (p.getFamily() == family) count++;
        return count;
    }

    /** فقط قارچ‌ها (گیاهان شب با تگ PlantTag.SHOORM) کاشته شده باشند */
    private static boolean onlyMushrooms(List<PlantType> planted) {
        if (planted.isEmpty()) return false;
        for (PlantType p : planted) {
            if (!p.getTags().contains(PlantTag.SHOORM)) return false;
        }
        return true;
    }

    /** تقارن باغچه نسبت به ردیف وسط */
    private static boolean isGardenSymmetric(CurrentGameData data) {
        Tile[][] grid = data.getGamePlay();
        int rows = grid.length;
        for (int i = 0; i < rows / 2; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (plantTypeAt(grid[i][j]) != plantTypeAt(grid[rows - 1 - i][j])) return false;
            }
        }
        return true;
    }

    /**
     * "No OCD": the garden must have NO mirror symmetry at all (middle row excluded).
     * Every column that contains at least one plant must be asymmetric, and at least one
     * planted column must exist. Intentionally a separate function from isGardenSymmetric:
     * a garden can be "not fully symmetric" while still having some symmetric columns.
     */
    private static boolean isGardenFullyAsymmetric(CurrentGameData data) {
        Tile[][] grid = data.getGamePlay();
        int rows = grid.length;
        boolean hasPlantedColumn = false;
        for (int j = 0; j < grid[0].length; j++) {
            boolean columnHasPlant = false;
            boolean columnSymmetric = true;
            for (int i = 0; i < rows / 2; i++) {
                PlantType top = plantTypeAt(grid[i][j]);
                PlantType bottom = plantTypeAt(grid[rows - 1 - i][j]);
                if (top != null || bottom != null) columnHasPlant = true;
                if (top != bottom) columnSymmetric = false;
            }
            if (!columnHasPlant) continue; // fully empty columns are neutral
            hasPlantedColumn = true;
            if (columnSymmetric) return false; // even one symmetric column fails the quest
        }
        return hasPlantedColumn;
    }

    private static PlantType plantTypeAt(Tile tile) {
        if (tile == null || tile.getPlant() == null) return null;
        return tile.getPlant().getPlantType();
    }
}
