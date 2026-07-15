package models;

import factories.ZombieFactory;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.Entity;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.ZombieType;
import models.gameModels.entities.zombies.Zombie;

public class Vase extends Entity {
    public enum Type { NORMAL, PLANT_VASE, GARGANTUAR_VASE }

    private Type type;
    private PlantType containedSeed;
    private ZombieType containedZombie;
    private boolean isBroken = false;

    public Vase(Type type, int row, int col) {
        this.type = type;
        this.setPosition(new Vec2(0, 0));
        this.getPosition().x = col * 100 + 50;
        this.getPosition().y = row * 100 + 50;

        switch (type) {
            case NORMAL -> {
                int rand = (int)(Math.random() * 100);
                int x = rand % 3;
                if (x == 0) {
                    containedZombie = null;
                    containedSeed = null;
                } else if (x == 1) {
                    containedZombie = null;
                    int plantsSize = GeneralApp.getInstance().getAllPlants().size();
                    if (plantsSize > 0) {
                        containedSeed = GeneralApp.getInstance().getAllPlants().get(rand % plantsSize);
                    }
                } else {
                    containedSeed = null;
                    int zombiesSize = GeneralApp.getInstance().getAllZombies().size();
                    if (zombiesSize > 0) {
                        containedZombie = GeneralApp.getInstance().getAllZombies().get(rand % zombiesSize);
                    }
                }
            }
            case PLANT_VASE -> {
                // کوزه سبز: حتماً یک گیاه تصادفی دارد
                containedZombie = null;
                int plantsSize = GeneralApp.getInstance().getAllPlants().size();
                if (plantsSize > 0) {
                    containedSeed = GeneralApp.getInstance().getAllPlants().get((int)(Math.random() * plantsSize));
                }
            }
            case GARGANTUAR_VASE -> {
                // کوزه بنفش: حتماً یک غول دارد
                containedSeed = null;
                containedZombie = ZombieType.GARGANTUAR;
            }
        }
    }

    public String breakVase() {
        if (isBroken) return "";
        isBroken = true;

        CurrentGameData gameData = CurrentGameData.getCurrentGameData();

        // ۱. کوزه شکسته و از سیستم رجیستری حذف می‌شود
        gameData.unregisterEntity(this);

        // ۲. خروج محتویات کوزه
        if (containedZombie != null) {
            Tile tile = gameData.findTile(this.getRow(), this.getColumn());

            // 🌟 ساخت زامبی با استفاده از فکتوری شما و تزریق آن به بازی
            Zombie zombie = ZombieFactory.createNewZombie(containedZombie, tile);

            if (zombie != null) {
                gameData.spawnZombie(zombie); // ثبت رسمی زامبی در موتور بازی
                return "A Zombie appeared from the vase at (" + this.getRow() + ", " + this.getColumn() + ")!";
            }
        } else if (containedSeed != null) {
            // افتادن بسته دانه روی زمین
            SeedPacketDrop seedDrop = new SeedPacketDrop(containedSeed, getRow(), getColumn());
            gameData.registerEntity(seedDrop);
            return "A Seed Packet dropped! Pick it up quickly.";
        }

        return "The vase was empty.";
    }

    @Override
    public String update() {
        // کوزه‌ها ثابت هستند و در هر تیک کاری انجام نمی‌دهند
        return "";
    }

    public Type getType() { return type; }
    public boolean isBroken() { return isBroken; }
    public void setBroken(boolean broken) { isBroken = broken; }

    // کلاس بذر رها شده (به صورت Public Static تا کنترلرها بتوانند پیدایش کنند)
    public static class SeedPacketDrop extends Entity {
        private PlantType plantType;
        private int aliveTicks = 0;
        private final int MAX_LIFETIME = 150;

        public SeedPacketDrop(PlantType plantType, int row, int col) {
            this.plantType = plantType;
            this.getPosition().x = col * 100 + 50;
            this.getPosition().y = row * 100 + 50;
        }

        public PlantType getPlantType() {
            return plantType;
        }

        @Override
        public String update() {
            aliveTicks++;
            // اگر بازیکن آن را برنداشت، از بازی حذف می‌شود
            if (aliveTicks >= MAX_LIFETIME) {
                CurrentGameData.getCurrentGameData().unregisterEntity(this);
                return "A Seed Packet disappeared from tile (" + getRow() + "," + getColumn() + ")!\n";
            }
            return "";
        }
    }
}