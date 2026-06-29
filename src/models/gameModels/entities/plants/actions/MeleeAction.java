package models.gameModels.entities.plants.actions;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.PlantState;
import services.TiledService;

import java.util.ArrayList;
import java.util.List;

public class MeleeAction implements PlantAction {

    // الگوهای مختلف ضربه زدن فیزیکی (بر اساس فایل دیتای شما)
    public enum MeleeTargetPattern {
        FRONT_AND_BACK, // برای Bonk Choy و Wasabi Whip
        AREA_3X3,       // برای Phat Beet و Gloom Vine
        FRONT_ONLY      // برای گیاهانی که فقط یک خانه جلویی را می‌زنند (مثل Parsnip)
    }

    private int damage;
    private int coolDownInTicks;
    private int animationDurationTicks;
    private MeleeTargetPattern pattern;

    private int currentTick;

    public MeleeAction(int damage, int coolDownInTicks, int animationDurationTicks, MeleeTargetPattern pattern) {
        this.damage = damage;
        this.coolDownInTicks = coolDownInTicks;
        this.animationDurationTicks = animationDurationTicks;
        this.pattern = pattern;

        // نکته مهم: تایمر را در ابتدا پر در نظر می‌گیریم تا گیاه به محض کاشته شدن
        // و دیدن اولین زامبی، بدون معطلی ضربه اول را بزند.
        this.currentTick = coolDownInTicks;
    }

    @Override
    public void update(Plant plant) {
        if (plant.getState() != null && plant.getState().toString().equals("DEAD")) {
            return;
        }

        switch (plant.getState()) {
            case ACTIONING:
                currentTick++;
                if (currentTick >= animationDurationTicks) {
                    // پایان انیمیشن ضربه زدن -> اعمال دمیج
                    executeAction(plant);

                    // ریست کردن تایمر برای شروع کول‌داونِ ضربه بعدی
                    currentTick = 0;
                    plant.setState(PlantState.IDLE);
                }
                break;

            default: // حالت IDLE
                // بررسی می‌کنیم که آیا زامبی‌ای در محدوده ضربه وجود دارد یا خیر
                if (hasTarget(plant)) {
                    currentTick++;
                    if (currentTick >= coolDownInTicks) {
                        currentTick = 0; // ریست برای استفاده در فاز انیمیشن
                        plant.setState(PlantState.ACTIONING);
                    }
                } else {
                    // اگر زامبی در محدوده نیست، تایمر کول‌داون پر می‌شود (تا حداکثر مجاز)
                    // این باعث می‌شود وقتی زامبی وارد محدوده شد، گیاه فوراً ضربه بزند
                    if (currentTick < coolDownInTicks) {
                        currentTick++;
                    }
                }
                break;
        }
    }

    @Override
    public void executeAction(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());

        // اعمال دمیج به زامبی‌های موجود در خانه‌های هدف
        for (Tile tile : targetTiles) {
            // در کلاس Tile شما یک متغیر private Zombie zombie; وجود دارد
            if (tile.getZombie() != null) {
                System.out.println(plant.getClass().getSimpleName() + " dealt " + damage + " melee damage!");

                // در اینجا متد دریافت دمیج زامبی را صدا می‌زنید:
                // tile.getZombie().takeDamage(damage);
            }
        }
    }

    // متد کمکی برای بررسی اینکه آیا اصلاً نیازی به شروع انیمیشن حمله هست یا نه
    private boolean hasTarget(Plant plant) {
        List<Tile> targetTiles = getTargetTiles(plant.getTile());
        for (Tile tile : targetTiles) {
            if (tile.getZombie() != null) {
                return true; // به محض پیدا کردن اولین زامبی در محدوده، true برمی‌گرداند
            }
        }
        return false;
    }

    // استخراج لیست خانه‌ها با استفاده از TiledService بر اساس الگوی گیاه
    private List<Tile> getTargetTiles(Tile centerTile) {
        List<Tile> tiles = new ArrayList<>();

        if (centerTile == null) return tiles;

        switch (pattern) {
            case FRONT_AND_BACK:
                tiles = TiledService.getInstance().getAdjacentFrontAndBackTiles(centerTile);
                break;

            case AREA_3X3:
                tiles = TiledService.getInstance().getTilesIn3x3Area(centerTile);
                break;

            case FRONT_ONLY:
                // برای این حالت، لیست خانه‌های جلو را می‌گیریم و فقط اولین خانه (چسبیده به گیاه) را نگه می‌داریم
                List<Tile> ahead = TiledService.getInstance().getTilesAheadInRow(centerTile);
                if (!ahead.isEmpty()) {
                    tiles.add(ahead.get(0));
                }
                break;
        }
        return tiles;
    }
}