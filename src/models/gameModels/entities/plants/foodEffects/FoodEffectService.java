package models.gameModels.entities.plants.foodEffects;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.Entity;
import models.gameModels.entities.PlantProjectile;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.projectile.BigNutProjectile;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieStrategies.MovementStrategies.MovingServices;
import models.gameModels.enums.LandType;
import models.gameModels.enums.ZombieState;

import java.util.ArrayList;

public class FoodEffectService {

    public void shoot(int counts, Plant plant) {
        ArrayList<Entity> livingThings = GeneralApp.getCurrentGameData().getCurrentLivingThings();
        int currentRow = plant.getRow();
        int currentCol = plant.getColumn();

        switch (plant.getPlantType()) {
            case "Peashooter":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile proj = new PlantProjectile("normal");
                    proj.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(proj);
                }
                break;

            case "Repeater":
                for (int i = 0; i < counts + 1; i++) {
                    if (i == counts / 2) {
                        BigNutProjectile bigProj = new BigNutProjectile(new PlantProjectile("normal"));
                        bigProj.setSpeed(new Vec2(currentRow, currentCol + 3));
                        livingThings.add(bigProj);
                    } else {
                        PlantProjectile proj = new PlantProjectile("normal");
                        proj.setSpeed(new Vec2(currentRow, currentCol + 3));
                        livingThings.add(proj);
                    }
                }
                break;

            case "Threepeater":
                for (int i = -1; i <= 1; i++) {
                    int targetRow = currentRow + i;
                    if (targetRow >= 0 && targetRow < 5) {
                        for (int j = 0; j < counts; j++) {
                            PlantProjectile proj = new PlantProjectile("normal");
                            proj.setSpeed(new Vec2(targetRow, currentCol + 3));
                            livingThings.add(proj);
                        }
                    }
                }
                break;

            case "Snow Pea":
                for (Entity entity : livingThings) {
                    if (entity instanceof Zombie zombie && zombie.getRow() == currentRow) {
                        zombie.setZombieState(ZombieState.FROZEN);
                        if (zombie.getSpeed() != null) {
                            zombie.getSpeed().setX(zombie.getSpeed().getX() * 0.5);
                        }
                    }
                }
                for (int i = 0; i < counts; i++) {
                    PlantProjectile proj = new PlantProjectile("icey");
                    proj.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(proj);
                }
                break;

            case "Rotobaga":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile p1 = new PlantProjectile("normal"); p1.setSpeed(new Vec2(currentRow - 1, currentCol + 1));
                    PlantProjectile p2 = new PlantProjectile("normal"); p2.setSpeed(new Vec2(currentRow + 1, currentCol + 1));
                    PlantProjectile p3 = new PlantProjectile("normal"); p3.setSpeed(new Vec2(currentRow - 1, currentCol - 1));
                    PlantProjectile p4 = new PlantProjectile("normal"); p4.setSpeed(new Vec2(currentRow + 1, currentCol - 1));
                    livingThings.add(p1); livingThings.add(p2); livingThings.add(p3); livingThings.add(p4);
                }
                break;

            case "Pea Pod":
                int heads = 5;
                for (int i = 0; i < heads; i++) {
                    BigNutProjectile bigProj = new BigNutProjectile(new PlantProjectile("normal"));
                    bigProj.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(bigProj);
                }
                break;

            case "Split Pea":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile pForward = new PlantProjectile("normal");
                    pForward.setSpeed(new Vec2(currentRow, currentCol + 3));
                    PlantProjectile pBackward = new PlantProjectile("normal");
                    pBackward.setSpeed(new Vec2(currentRow, currentCol - 3));
                    livingThings.add(pForward);
                    livingThings.add(pBackward);
                }
                break;

            case "Citron":
                PlantProjectile plasma = new PlantProjectile("plasma_heavy");
                plasma.setSpeed(new Vec2(currentRow, currentCol + 5));
                livingThings.add(plasma);
                break;

            case "Bowling Bulb":
                for (int i = 0; i < 3; i++) {
                    PlantProjectile bulb = new PlantProjectile("explosive_bulb");
                    bulb.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(bulb);
                }
                break;

            case "Cactus":
                PlantProjectile spike = new PlantProjectile("electric_spike");
                spike.setSpeed(new Vec2(currentRow, currentCol + 4));
                livingThings.add(spike);
                break;

            case "Fire Peashooter":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile fireProj = new PlantProjectile("fire");
                    fireProj.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(fireProj);
                }
                break;

            case "Starfruit":
                for (int i = 0; i < counts; i++) {
                    Vec2[] dirs = {
                            new Vec2(currentRow, currentCol + 3), new Vec2(currentRow, currentCol - 3),
                            new Vec2(currentRow - 1, currentCol), new Vec2(currentRow + 1, currentCol),
                            new Vec2(currentRow - 1, currentCol + 2)
                    };
                    for (Vec2 dir : dirs) {
                        PlantProjectile star = new PlantProjectile("star");
                        star.setSpeed(dir);
                        livingThings.add(star);
                    }
                }
                break;

            case "Goo Peashooter":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile poisonProj = new PlantProjectile("poison");
                    poisonProj.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(poisonProj);
                }
                break;

            case "Mega Gatling Pea":
                for (int i = 0; i < counts * 2; i++) {
                    PlantProjectile proj = new PlantProjectile("normal");
                    proj.setSpeed(new Vec2(currentRow, currentCol + 4));
                    livingThings.add(proj);
                }
                for (int i = 0; i < 4; i++) {
                    BigNutProjectile bigProj = new BigNutProjectile(new PlantProjectile("normal"));
                    bigProj.setSpeed(new Vec2(currentRow, currentCol + 4));
                    livingThings.add(bigProj);
                }
                break;

            case "Sea-shroom":
            case "Puff-shroom":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile spore = new PlantProjectile("spore");
                    spore.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(spore);
                }
                for (Entity entity : livingThings) {
                    if (entity instanceof Plant p && (p.getPlantType().equals("Sea-shroom") || p.getPlantType().equals("Puff-shroom"))) {
                        // p.resetLifeTime();
                    }
                }
                break;

            case "Cat-tail":
                for (int i = 0; i < counts; i++) {
                    PlantProjectile homingSpike = new PlantProjectile("homing_spike");
                    homingSpike.setSpeed(new Vec2(currentRow, currentCol + 3));
                    livingThings.add(homingSpike);
                }
                break;

            //and those throwing as projectile

            default:
                break;
        }
    }


    public void generateSun(int amount) {
        GeneralApp.getCurrentGameData().setSunAmount(GeneralApp.getCurrentGameData().getSunAmount() + amount);
    }

    public void makeSelfVisions(Plant plant) {
        Tile[][] gameplay = GeneralApp.getCurrentGame().getGameplay();
        for (int i = 0; i < gameplay.length; i++) {
            for (int j = 0; j < gameplay[i].length; j++) {
                if (gameplay[i][j].getLandType() == LandType.WATER && gameplay[i][j].getPlant() == null) {
                    // تولید لیلی‌پد جدید
                }
            }
        }
    }

    public void areaDamage(Plant plant) {

        int range = 3;
        int damage = 0;
        int duration = 10; // default

        switch (plant.getPlantType()) {
            case "Bonk Choy":
                damage = 15;
                break;
            case "Phat Beet":
                damage = 15;
                duration = 1;
                range = 5;
                break;
            case "Wasabi Whip":
                damage = 40;
                break;
            case "KiwiBeast":
                damage = 45;
                break;
        }

        double y = plant.getRow();
        double x = plant.getColumn();

        Tile[][] tiles = GeneralApp.getCurrentGame().getGameplay();
        ArrayList<Zombie> entities = GeneralApp.getCurrentGameData().getZombies();

        for (int i = 0; i < entities.size(); i++) {
            double yy = entities.get(i).getPosition().getY();
            double xx = entities.get(i).getPosition().getX();

            if ((x - xx <= 3 || xx -x <= 3) && (y -yy <= 3 || yy - y <= 3)){
                // call damage function for damage
            }
        }
    }

    public void swapToGargantuar(Plant plant) {
        // for all korande to Gragan using factory
    }

    public void freezeAndShoot(int lane) {
        for (int i = 0; i < GeneralApp.getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity entity = GeneralApp.getCurrentGameData().getCurrentLivingThings().get(i);
            if (entity instanceof Zombie zombie && zombie.getRow() == lane) {
                zombie.setZombieState(ZombieState.FROZEN);
                zombie.getSpeed().setX(0); // توقف سرعت بجای کاهش
            }
        }
    }

    public void plasmaShoot(int lane) {
        Tile[][] game = GeneralApp.getCurrentGame().getGameplay();
        for(int i = 0; i < 8; i++) {
            if (game[lane][i].getZombie() != null) {
                //call deal damage for 800
            }
        }
    }

    public void hipnotize() {
        ArrayList<Entity> entities = GeneralApp.getCurrentGameData().getCurrentLivingThings();
        ArrayList<Zombie> zombies = new ArrayList<>();
        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i) instanceof Zombie) zombies.add((Zombie) entities.get(i));
        }

        int hypoCount = (int) (Math.random() * 100) % zombies.size();

        for (int i = 0; i < hypoCount; i++) {
            int index = (int)(Math.random() * 100) % zombies.size();
            zombies.get(index);//set state hypo
        }

    }

    public void destroyZombie(Plant plant) {
        int destroyedCount = 0;
        ArrayList<Entity> entities = GeneralApp.getCurrentGameData().getCurrentLivingThings();
        ArrayList<Zombie> zombies = new ArrayList<>();

        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i) instanceof Zombie) zombies.add((Zombie) entities.get(i));
        }

        switch (plant.getPlantType()) {
            case "Squash":
                destroyedCount = 2;
                break;
            case "Tangle Kelp":
                destroyedCount =(int) (Math.random() * 100 % zombies.size());
                break;
            case "Chomper":
                destroyedCount = 3;
                break;
        }

        for (int i = 0; i < destroyedCount; i++) {
            int index = (int)(Math.random() * 100) % zombies.size();
            if(zombies.get(index).getColumn() == 1) GeneralApp.getCurrentGameData().setZombiesKilledInFirstColumn(1);
            zombies.remove(index);
        }
    }

    public void attractMetals(String type) {

    }

    public void generateBlueFire() {
        ArrayList<Entity> entities = GeneralApp.getCurrentGameData().getCurrentLivingThings();
        ArrayList<models.gameModels.entities.projectile.PlantProjectile> plantProjectiles = new ArrayList<>();

        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i) instanceof models.gameModels.entities.projectile.PlantProjectile) plantProjectiles.add((models.gameModels.entities.projectile.PlantProjectile) entities.get(i));
        }

        for (int i = 0; i < plantProjectiles.size(); i++) {
            plantProjectiles.get(i).setDamage3ple(true);
        }
    }

    public void attractZombies(Plant plant) {
        ArrayList<Entity> entities = GeneralApp.getCurrentGameData().getCurrentLivingThings();

        if (plant.getPlantType().equals("Chomper")) {
            // بلعیدن همزمان 3 زامبی از فاصله دور
            int chomped = 0;
            for (int i = entities.size() - 1; i >= 0; i--) {
                if (entities.get(i) instanceof Zombie zombie && zombie.getRow() == plant.getRow()) {
                    entities.remove(i);
                    chomped++;
                    if (chomped >= 3) break;
                }
            }
        } else if (plant.getPlantType().equals("Sweet Potato")) {
            // جذب تمام زامبی‌های اطراف و بازیابی کامل جان
            for (Entity entity : entities) {
                if (entity instanceof Zombie zombie && Math.abs(zombie.getRow() - plant.getRow()) <= 1) {
                    zombie.setRow(plant.getRow()); // کشاندن زامبی به ردیف Sweet Potato
                }
            }
        }
    }

    public void forceLaneChanging(Plant plant) {
        for (int i = 0; i < CurrentGameData.getCurrentGameData().getCurrentLivingThings().size(); i++) {
            Entity x = CurrentGameData.getCurrentGameData().getCurrentLivingThings().get(i);

            if (x instanceof Zombie) {
                MovingServices.normalLaneChanging((Zombie) x);
            }
        }
    }

//    public void soundDamage(Plant plant) {
//        if (plant.getPlantType().equals("Phat Beet")) {
//            // ضربه صوتی بسیار قدرتمند به تمام زامبی‌های اطراف (شعاع 3x3)
//            for (Entity entity : GeneralApp.getCurrentGameData().getCurrentLivingThings()) {
//                if (entity instanceof Zombie zombie) {
//                    if (Math.abs(zombie.getRow() - plant.getRow()) <= 1 /* و شرط ستون */) {
//                        // اعمال دمیج بالا
//                    }
//                }
//            }
//        } else if (plant.getPlantType().equals("Kiwibeast")) {
//            // پرش و کوبیدن محکم به زمین
//        } else if (plant.getPlantType().equals("Bonk Choy")) {
//            // مشت زدن رگباری در شعاع 3x3
//        }
//    }

    public void freeze(Plant plant) {
        for (Entity entity : GeneralApp.getCurrentGameData().getCurrentLivingThings()) {
            if (entity instanceof Zombie zombie) {
                zombie.setZombieState(ZombieState.FROZEN);
                zombie.getSpeed().setX(0);
            }
        }
    }

    public void drwonZombies(Plant plant) {

    }

//    public void throwing(String type) {
//        ArrayList<Entity> livingThings = GeneralApp.getCurrentGameData().getCurrentLivingThings();
//        // پرتاب برای Cabbage-pult (چند زامبی تصادفی)، Kernel-pult (کره برای همه)، Melon-pult و ...
//        if (type.equals("Kernel-pult")) {
//            for (Entity entity : livingThings) {
//                if (entity instanceof Zombie zombie) {
//                    // اعمال کره برای متوقف کردن روی همه زامبی‌ها
//                    zombie.getSpeed().setX(0);
//                }
//            }
//        } else {
//            // پرتاب برای بقیه مثل هندوانه و فلفل به زامبی‌های تصادفی
//            int thrown = 0;
//            for (Entity entity : livingThings) {
//                if (entity instanceof Zombie zombie) {
//                    PlantProjectile p = new PlantProjectile(type);
//                    // p.setTarget(zombie); // در صورت وجود سیستم هدف‌گیری
//                    livingThings.add(p);
//                    thrown++;
//                    if (thrown >= 3) break; // مثلا به 3 زامبی رندوم پرتاب شود
//                }
//            }
//        }
//    }
}
