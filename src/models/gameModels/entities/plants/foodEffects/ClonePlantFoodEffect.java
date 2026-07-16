package models.gameModels.entities.plants.foodEffects;

import controllers.menues.GameController;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import services.GameMechanismServices;
import services.TiledService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClonePlantFoodEffect implements PlantFoodEffect {

    private int clonesToSpawn;
    private int animationDurationTicks;

    private int currentTick = 0;
    private boolean effectApplied = false;
    private boolean finished = false;

    public ClonePlantFoodEffect(int clonesToSpawn, int animationDurationTicks) {
        this.clonesToSpawn = clonesToSpawn;
        this.animationDurationTicks = animationDurationTicks;
    }

    @Override
    public String update(Plant plant) {
        if (finished) return "";

        if (!effectApplied) {
            executeEffect(plant);
            effectApplied = true;
        }

        currentTick++;
        if (currentTick >= animationDurationTicks) {
            finished = true;
        }
        return "";
    }

    @Override
    public boolean isFinished() {
        return finished;
    }


    @Override
    public void executeEffect(Plant plant) {
        // ۱. مسلح شدن آنی گیاه اصلی از طریق ارسال باف به اکشن
        // (اگر اسم گترِ اکشن در کلاس Plant شما چیز دیگری است، آن را جایگزین کنید)
        if (plant.getNormalAction() != null) {
            plant.getNormalAction().applyBuff("INSTANT_ARM");
        }

        // ۲. پیدا کردن تایل‌های خالی
        List<Tile> emptyTiles = new ArrayList<>();
        for (Tile tile : TiledService.getInstance().getAllTiles()) {
            if (tile.getPlants().isEmpty()) { // TODO: canPlant check with controller
                emptyTiles.add(tile);
            }
        }

        Collections.shuffle(emptyTiles);
        int spawned = 0;

        // ۳. پرتاب کلون‌ها و مسلح کردن آنی آن‌ها
        // Plant Food: spawn armed clones of this plant on random empty tiles
        GameMechanismServices mechanismServices = new GameMechanismServices();
        for (Tile tile : emptyTiles) {
            if (spawned >= clonesToSpawn) break;

            Plant clone = new factories.PlantFactory().createNewPlant(plant.getPlantType());
            if (!mechanismServices.checkCanPlant(clone, tile)) continue;

            mechanismServices.addPlant(clone, tile, models.gameModels.CurrentGameData.getCurrentGameData());

            // arm the freshly planted clone instantly (e.g. Potato Mine)
            if (clone.getNormalAction() != null) {
                clone.getNormalAction().applyBuff("INSTANT_ARM");
            }
            spawned++;
        }
    }
        @Override
        public void reset() {
            this.currentTick = 0;
            this.effectApplied = false;
            this.finished = false;

         }

}