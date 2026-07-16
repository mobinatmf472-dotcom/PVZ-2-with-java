package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.projectile.ZombieProjectile; // فرض بر وجود کلاس پرتابه زامبی

public class PeashooterZombieAbility implements ZombieAbility {
    private int coolDownInTicks = 15; // شلیک هر ۱.۵ ثانیه (۱۵ تیک)
    private int currentTick = 0;
    private int damage = 20;
    private Zombie zombie;

    public PeashooterZombieAbility(Zombie zombie) {
        this.zombie = zombie;
    }

    @Override
    public void update() {
        if (zombie == null || zombie.getHp() <= 0) return;

        // اگر گیاهی در جلوی زامبی وجود دارد، تایمر شلیک جلو می‌رود
        if (hasPlantsAhead()) {
            currentTick++;
            if (currentTick >= coolDownInTicks) {
                currentTick = 0;
                shoot();
            }
        } else {
            currentTick = 0; // ریست شدن تایمر در صورت نبود هدف
        }
    }

    // بررسی وجود گیاه در خانه‌های سمت چپ زامبی
    private boolean hasPlantsAhead() {
        int row = zombie.getRow();
        int col = zombie.getColumn();
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return false;

        Tile[][] gamePlay = gameData.getGamePlay();
        // خانه‌های قبل از ستون فعلی زامبی در همان ردیف را چک می‌کند
        for (int c = 0; c < col; c++) {
            Tile tile = gamePlay[row][c];
            if (tile != null && !tile.getPlants().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void shoot() {
        Tile tile = zombie.getTile();
        if (tile == null) return;

        System.out.println(zombie.getType() + " shot a pea forward!");

        // شلیک تیر به سمت چپ با سرعت منفی در محور X
        // اگر سیستم پروژکتایل شما کلاس متفاوتی دارد، آن را اینجا نمونه‌سازی کنید
        ZombieProjectile pea = new ZombieProjectile(zombie, 40, false);
        CurrentGameData.getCurrentGameData().getProjectiles().add(pea);
    }
}