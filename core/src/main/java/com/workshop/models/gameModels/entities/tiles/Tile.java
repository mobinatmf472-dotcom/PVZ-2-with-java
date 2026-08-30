package com.workshop.models.gameModels.entities.tiles;

import com.workshop.ObjectDTO.TileDTO;
import com.workshop.models.Vase;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Barrel;
import com.workshop.models.gameModels.entities.Grave;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.bowlingWallNut.BowlingWallNut;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.TileType;

import java.util.ArrayList;

public class Tile extends Entity {

    protected int row;
    protected int col;

    private TileType type = TileType.NORMAL;

    private Grave grave;
    private Barrel barrel;

    private Direction slipDirection;

    private boolean leafy;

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

    public Tile(TileType type, int row, int col) {
        super();
        this.type = (type != null) ? type : TileType.NORMAL;
        this.row = row;
        this.col = col;
    }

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

    public ArrayList<Plant> getPlants() {
        return plants;
    }

    public void addPlant(Plant plant) {
        plants.add(plant);
    }

    public void removePlant(Plant plant) {
        plants.remove(plant);
    }

    public Plant getPlant() {
        if (!plants.isEmpty()) return plants.get(0);
        return null;
    }

    public Plant getTopPlant() {
        if (plants.isEmpty()) return null;
        return plants.get(plants.size() - 1);
    }

    public Plant getTargetPlantForZombie() {
        if (plants.isEmpty()) return null;
        for (int index = plants.size() - 1; index >= 0; index--) {
            if (plants.get(index).hasTag(PlantTag.CAN_PLANT_ON_OTHERS)) {
                return plants.get(index);
            }
        }
        return getTopPlant();
    }

    public Plant findPumpkin() {
        for (Plant plant : plants) {
            if (plant != null && plant.getPlantType() == PlantType.PUMPKIN) return plant;
        }
        return null;
    }

    public Plant findInnerPlant() {
        for (Plant plant : plants) {
            if (plant != null && plant.getPlantType() != PlantType.PUMPKIN) return plant;
        }
        return null;
    }

    // اول کدو؛ اگر کدو هنوز زره دارد و گیاه دیگری روی تایل باشد، فودافکت به آن گیاه می‌رسد
    public Plant getPlantFoodTarget() {
        Plant pumpkin = findPumpkin();
        Plant inner = findInnerPlant();
        if (pumpkin != null && !pumpkin.hasArmor()) return pumpkin;
        if (pumpkin != null && pumpkin.hasArmor() && inner != null && inner.hasFoodEffect()) return inner;
        if (pumpkin != null) return pumpkin;
        return getPlant();
    }

    public int countPlantsOfType(PlantType type) {
        int count = 0;
        for (Plant plant : plants) {
            if (plant.getPlantType() == type) count++;
        }
        return count;
    }

    public ArrayList<Zombie> getZombies() {
        return zombies;
    }

    public void addZombie(Zombie zombie) {
        zombies.add(zombie);
    }

    public void removeZombie(Zombie zombie) {
        zombies.remove(zombie);
    }

    public ArrayList<Sun> getSuns() {
        return suns;
    }

    public void addSun(Sun sun) {
        suns.add(sun);
    }

    public void removeSun(Sun sun) {
        suns.remove(sun);
    }

    public ArrayList<BowlingWallNut> getBowlingWallNuts() {
        return bowlingWallNuts;
    }

    public void removeBowlingWallNut(BowlingWallNut bowlingWallNut) { bowlingWallNuts.remove(bowlingWallNut); }

    public Vase getVase() {
        return vase;
    }
    public void removeVase() { vase = null; }

    public void setVase(Vase vase) {
        this.vase = vase;
    }

    private boolean lowBeach = false;
    public boolean isLowBeach() { return lowBeach; }
    public void setLowBeach(boolean lowBeach) { this.lowBeach = lowBeach; }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isEmpty() {
        return plants.isEmpty() && zombies.isEmpty();
    }

    public boolean isFull() {
        return !plants.isEmpty() || grave != null || barrel != null;
    }

    public String destroyGraveAndReleaseBonus() {
        if (grave == null) return "";
        String released = "";
        if (grave.getBonus() == Grave.GraveBonus.SUN_50) {
            // فیکسِ باگ (طبقِ درخواستِ کاربر): پاداشِ خورشیدِ قبر دیگر مستقیم به منابعِ بازیکن
            // اضافه نمی‌شود؛ دقیقاً مثلِ خورشیدهایی که از گیاهان تولید می‌شوند (مثلاً
            // ProduceSunAction) روی همینِ تایل ظاهر می‌شود تا بازیکن خودش کلیکش کند و جمعش کند.
            // SunType.SPECIAL همان مقدارِ ۵۰ سانِ قبلی (GraveBonus.SUN_50) را حفظ می‌کند.
            // Sun.collect() خودش در لحظه‌ی جمع‌شدن هم sunAmount را زیاد می‌کند و هم
            // QuestService.onSunCollected را صدا می‌زند
            new Sun(this, 5.0f, com.workshop.models.gameModels.enums.SunType.SPECIAL, true);
            released = " It also released a sun! Collect it from the ground.";
        } else if (grave.getBonus() == Grave.GraveBonus.PLANT_FOOD) {
            // فیکسِ باگ: مثلِ بالا، غذای گیاه هم دیگر مستقیم اضافه نمی‌شود، بلکه با همان مکانیزمِ
            // افتادنِ غذای گیاهِ زامبیِ درخشان (PlantFoodDrop) روی زمین می‌افتد تا بازیکن کالکتش کند
            new com.workshop.models.gameModels.entities.PlantFoodDrop(this);
            CurrentGameData.postCollectPlantFoodMessage();
            released = " It also released a plant food! Collect it from the ground.";
        }
        grave = null;
        return released;
    }

    @Override
    // هر فریم موجودیت‌های داخل تایل را به‌روز می‌کند
    public void update(float delta) {
        if (grave != null && grave.getHp() <= 0) {
            destroyGraveAndReleaseBonus();
        }

        CurrentGameData currentGameData = CurrentGameData.getCurrentGameData();

        zombies.clear();
        plants.clear();
        suns.clear();

        for (Zombie zombie : currentGameData.getZombies()) {
            if (zombie.getRow() == row && zombie.getColumn() == col) {
                zombies.add(zombie);
            }
        }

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

    }

    @Override
    public  int getColumn(){
        return this.col;
    }

    // وضعیت تایل را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public TileDTO toDTO() {
        TileDTO dto = new TileDTO();

        dto.row = this.row;
        dto.col = this.col;
        dto.type = this.type;
        dto.slipDirection = this.slipDirection;
        dto.leafy = this.leafy;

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

    public void restoreFromDTO(TileDTO dto) {
        this.type = dto.type;
        this.slipDirection = dto.slipDirection;
        this.leafy = dto.leafy;

        if (dto.hasGrave) {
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
