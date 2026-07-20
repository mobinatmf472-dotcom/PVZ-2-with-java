package models.gameModels.entities.tiles;

import ObjectDTO.TileDTO;
import models.Vase;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Entity;
import models.gameModels.entities.Barrel;
import models.gameModels.entities.Grave;
import models.gameModels.entities.Sun;
import models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.Direction;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.TileType;

import java.util.ArrayList;

/**
 * 🌟 معماری جدید تایل — یک کلاس واحد به جای ۶ زیرکلاس:
 * - نوع زمین با enum TileType مشخص می‌شود (NORMAL, WATER, FROZEN, NECROMANCY, SLIPPERY)
 * - قبر دیگر نوع تایل نیست؛ یک ویژگی است که هر تایلی می‌تواند داشته باشد (grave != null)
 *   → هم برای مصر باستان و هم عصر تاریکی کار می‌کند و Tomb Raiser دیگر مجبور نیست تایل را عوض کند
 * - داده‌های خاص هر نوع (جهت لیزی، برگ روی آب) فیلدهای سادهٔ همین کلاس هستند
 */
public class Tile extends Entity {

    protected int row;
    protected int col;

    /** نوع زمین این خانه — پیش‌فرض زمین معمولی */
    private TileType type = TileType.NORMAL;

    /** قبر روی این خانه (null یعنی قبر ندارد) */
    private Grave grave;
    private Barrel barrel; // Barrel Roller barrel on this tile (tile feature like grave)

    /** جهت سر خوردن — فقط برای type == SLIPPERY معنا دارد */
    private Direction slipDirection;

    /** آیا روی آب برگ (Lily Pad و مشابه) هست — فقط برای type == WATER معنا دارد */
    private boolean leafy;

    // ترتیب لیست مهم است: از پایین (اولین گیاه کاشته‌شده، مثل Lily Pad) به بالا (آخرین گیاه، مثل Pumpkin)
    private ArrayList<Plant> plants = new ArrayList<>();
    private ArrayList<Zombie> zombies = new ArrayList<>();
    private ArrayList<Sun> suns = new ArrayList<>();
    private ArrayList<BowlingWallNut> bowlingWallNuts = new ArrayList<>();
    public Vase vase = null;

    public Tile() {
        super();
    }

    public Tile(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** سازنده اصلی معماری جدید: نوع + مختصات */
    public Tile(TileType type, int row, int col) {
        super();
        this.type = (type != null) ? type : TileType.NORMAL;
        this.row = row;
        this.col = col;
    }

    // ================== TileType / Grave / ویژگی‌های نوع ==================

    public TileType getType() {
        return type;
    }

    public void setType(TileType type) {
        this.type = (type != null) ? type : TileType.NORMAL;
    }

    public Grave getGrave() {
        return grave;
    }

    public void setGrave(Grave grave) {
        this.grave = grave;
    }

    public boolean hasGrave() {
        return grave != null;
    }

    public Barrel getBarrel() {
        return barrel;
    }

    public void setBarrel(Barrel barrel) {
        this.barrel = barrel;
        if (barrel != null) barrel.setTile(this);
    }

    public boolean hasBarrel() {
        return barrel != null;
    }

    // 🌟 Beghouled: چاله‌ای که بعد از خورده شدن گیاه توسط زامبی ایجاد می‌شود
    // و دیگر هیچ گیاهی تا آخر بازی روی آن قرار نمی‌گیرد (طبق داک)
    private boolean crater = false;

    public boolean hasCrater() {
        return crater;
    }

    public void setCrater(boolean crater) {
        this.crater = crater;
    }

    public Direction getSlipDirection() {
        return slipDirection;
    }

    public void setSlipDirection(Direction slipDirection) {
        this.slipDirection = slipDirection;
    }

    public boolean isLeafy() {
        return leafy;
    }

    public void setLeafy(boolean leafy) {
        this.leafy = leafy;
    }

    // ================== Plants ==================
    public ArrayList<Plant> getPlants() {
        return plants;
    }

    public void addPlant(Plant plant) {
        plants.add(plant);
    }

    public void removePlant(Plant plant) {
        plants.remove(plant);
    }

    // برای هماهنگی با کدهای قبلی که نیاز به چک کردن یک گیاه داشتند
    public Plant getPlant() {
        if (!plants.isEmpty()) return plants.get(0);
        return null;
    }

    // گیاه زیری (مثلا Lily Pad)
    public Plant getBottomPlant() {
        if (plants.isEmpty()) return null;
        return plants.get(0);
    }

    // گیاه رویی (مثلا Pumpkin یا گیاهی که روی Lily Pad کاشته شده)
    public Plant getTopPlant() {
        if (plants.isEmpty()) return null;
        return plants.get(plants.size() - 1);
    }

    // گیاهی که زامبی باید آن را بخورد:
    // اول گیاه محافظ (مثل Pumpkin که روی بقیه کاشته می‌شود)، در غیر این صورت بالاترین گیاه
    public Plant getTargetPlantForZombie() {
        if (plants.isEmpty()) return null;
        for (int i = plants.size() - 1; i >= 0; i--) {
            if (plants.get(i).hasTag(PlantTag.CAN_PLANT_ON_OTHERS)) {
                return plants.get(i);
            }
        }
        return getTopPlant();
    }

    // تعداد گیاهان هم‌نوع روی این خانه (برای سقف ۵تایی Pea Pod)
    public int countPlantsOfType(PlantType type) {
        int count = 0;
        for (Plant plant : plants) {
            if (plant.getPlantType() == type) count++;
        }
        return count;
    }


    // ================== Zombies ==================
    public ArrayList<Zombie> getZombies() {
        return zombies;
    }

    public void addZombie(Zombie zombie) {
        zombies.add(zombie);
    }

    public void removeZombie(Zombie zombie) {
        zombies.remove(zombie);
    }

    // برای جلوگیری از خراب شدن کدهای قبلی (مثل کلاس‌های FoodEffect)
    // این متد اولین زامبیِ روی این خانه رو برمی‌گردونه
    public Zombie getZombie() {
        if (!zombies.isEmpty()) return zombies.get(0);
        return null;
    }


    // ================== Suns ==================
    public ArrayList<Sun> getSuns() {
        return suns;
    }

    public void addSun(Sun sun) {
        suns.add(sun);
    }

    public void removeSun(Sun sun) {
        suns.remove(sun);
    }

    public Sun getSun() {
        if (!suns.isEmpty()) return suns.get(0);
        return null;
    }

    //================== Bowling =====================
    public ArrayList<BowlingWallNut> getBowlingWallNuts() {
        return bowlingWallNuts;
    }

    public void removeBowlingWallNut(BowlingWallNut bowlingWallNut) { bowlingWallNuts.remove(bowlingWallNut); }

    //================== Tile ========================
    public Vase getVase() {
        return vase;
    }
    public void removeVase() { vase = null; }

    public void setVase(Vase vase) {
        this.vase = vase;
    }

    // Big Wave Beach: low beach tiles are shown with @ in show map
    private boolean lowBeach = false;
    public boolean isLowBeach() { return lowBeach; }
    public void setLowBeach(boolean lowBeach) { this.lowBeach = lowBeach; }

    // ================== Tile Logic ==================
    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // خالی بودن کامل خانه (مثلا برای انتخاب خانه آبی خالی)
    public boolean isEmpty() {
        return plants.isEmpty() && zombies.isEmpty();
    }

    // قابل کاشت بودن پایه؛ قانون کامل روی‌هم‌کاری (stack) در GameMechanismServices.checkCanPlant است
    // 🌟 خانهٔ دارای قبر غیرقابل کاشت است (قبلا فقط در GraveTile بود)
    public boolean isPlantable() {
        return plants.isEmpty() && grave == null && barrel == null && !crater;
    }

    // یعنی حداقل یک گیاه یا قبر روی خانه هست (برای کاشت روی هم باید checkCanPlant چک شود)
    public boolean isFull() {
        return !plants.isEmpty() || grave != null || barrel != null;
    }

    /**
     * Destroys the grave on this tile and releases its bonus (Dark Ages doc:
     * some graves hold 50 sun or a plant food that the player gets when the
     * grave is destroyed). Returns a message suffix describing what was
     * released, or an empty string if the grave held nothing.
     */
    public String destroyGraveAndReleaseBonus() {
        if (grave == null) return "";
        String released = "";
        if (grave.getBonus() == Grave.GraveBonus.SUN_50) {
            CurrentGameData.getCurrentGameData().increaseSun(50);
            services.QuestService.onSunCollected(50);
            released = " It also released 50 sun!";
        } else if (grave.getBonus() == Grave.GraveBonus.PLANT_FOOD) {
            CurrentGameData.getCurrentGameData().increasePlantFood();
            released = " It also released a plant food!";
        }
        grave = null;
        return released;
    }

    @Override
    public String update() {
        // 🌟 منطق قبلی GraveTile: وقتی جان قبر صفر شد، خانه دوباره زمین عادی (بدون قبر) می‌شود
        if (grave != null && grave.getHp() <= 0) {
            String released = destroyGraveAndReleaseBonus();
            CurrentGameData.postMessage("The grave at (" + col + ", " + row + ") was destroyed!" + released);
        }

        CurrentGameData currentGameData = CurrentGameData.getCurrentGameData();

        // نکته حیاتی: قبل از جستجو در هر فریم، باید لیست‌های قبلی پاک شوند
        // در غیر این صورت زامبی‌ها بی‌نهایت کپی می‌شوند!
        zombies.clear();
        plants.clear();
        suns.clear();

        for (Zombie zombie : currentGameData.getZombies()) {
            if (zombie.getRow() == row && zombie.getColumn() == col) {
                zombies.add(zombie);
            }
        }

        // ترتیب لیست سراسری، همان ترتیب کاشت است؛ پس ترتیب پایین به بالای stack حفظ می‌شود
        for (Plant plant : currentGameData.getPlants()) {
            if (plant.getRow() == row && plant.getColumn() == col) {
                plants.add(plant);
            }
        }

        for (Sun sun : currentGameData.getSunsOnFloor()) {
            Tile target = sun.getTile();
            boolean matchesTargetTile = (target != null && target.getRow() == row && target.getCol() == col);
            boolean matchesPosition = (target == null && sun.getRow() == row && sun.getColumn() == col);
            if (matchesTargetTile || matchesPosition) {
                suns.add(sun);
            }
        }

        return "";
    }

    @Override
    public  int getColumn(){
        return this.col;
    }

    // ================== متدهای سیستم ذخیره‌سازی و بازیابی (Save/Load) ==================

    /**
     * وضعیت تایل، نوع زمین و قبر آن را به یک DTO سبک تبدیل می‌کند.
     */
    public TileDTO toDTO() {
        TileDTO dto = new TileDTO();

        dto.row = this.row;
        dto.col = this.col;
        dto.type = this.type;
        dto.slipDirection = this.slipDirection;
        dto.leafy = this.leafy;

        // اگر تایل قبر دارد، دیتای حیاتی قبر را هم ذخیره می‌کنیم
        if (this.grave != null) {
            dto.hasGrave = true;
            dto.graveHp = this.grave.getHp();
        } else {
            dto.hasGrave = false;
        }
        if (this.barrel != null) {
            dto.hasBarrel = true;
            dto.barrelHp = this.barrel.getHp();
        } else {
            dto.hasBarrel = false;
        }

        return dto;
    }

    /**
     * ویژگی‌های خوانده شده از فایل سیو را روی این تایل خام اعمال می‌کند.
     */
    public void restoreFromDTO(TileDTO dto) {
        this.type = dto.type;
        this.slipDirection = dto.slipDirection;
        this.leafy = dto.leafy;

        // بازسازی قبر در صورت وجود در فایل سیو
        if (dto.hasGrave) {
            // توجه: سازنده Grave را بسته به ساختار کلاس خودت تنظیم کن
            // معمولا قبر به صورت new Grave(hp) ساخته می‌شود
            this.grave = new Grave();
            this.grave.setHp(dto.graveHp);
        } else {
            this.grave = null;
        }
        if (dto.hasBarrel) {
            this.barrel = new Barrel();
            this.barrel.setHp(dto.barrelHp);
        } else {
            this.barrel = null;
        }
    }



}
