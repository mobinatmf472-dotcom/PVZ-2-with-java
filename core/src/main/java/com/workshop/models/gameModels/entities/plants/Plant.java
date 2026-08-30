package com.workshop.models.gameModels.entities.plants;

import com.workshop.ObjectDTO.PlantDTO;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.effects.Effect;
import com.workshop.models.gameModels.effects.Octopus;
import com.workshop.models.gameModels.effects.PlantFrozen;
import com.workshop.models.gameModels.entities.CombatLivings;
import com.workshop.models.gameModels.entities.GridObject;
import com.workshop.models.gameModels.entities.plants.actions.PlantAction;
import com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantState;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.PlantType;


import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;

public class Plant extends CombatLivings implements GridObject {

    private Tile tile;
    private Tile displayTile;
    private final List<PlantTag> tags;
    private final PlantAction action;
    private final PlantFoodEffect plantFoodEffect;
    private List<Effect> effects = new ArrayList<>();
    private PlantState state = PlantState.IDLE;
    private int sunCost;
    private Spect spect;
    private final PlantType plantType;

    private int level = 1;
    private double rechargeModifier = 0;
    private float lifespanSeconds = -1; // was lifespanTicks (10 ticks = 1 second)
    private float ageSeconds = 0; // was ageTicks
    private int plantFoodChanceBonus = 0;
    private int savedRow = -1;
    private int savedCol = -1;

    private PlantState previousState;
    private float hitDurationSeconds = 0.3f; // was hitDurationTicks = 10
    private float currentHitSeconds = 0f; // was currentHitTick
    private int armorPoints = 0;

    // مدتِ نمایشِ انیمیشنِ ورود (intro) مینت‌ها — برای هر نوع جدا در PlantType.getMintIntroDurationSeconds
    private float introSecondsRemaining = 0f;

    public Plant(int firstHp,PlantAction action, PlantType plantType, List<PlantTag> tags) {
        super(firstHp);
        this.action = action;
        this.plantFoodEffect = plantType.createFoodEffect();
        this.plantType = plantType;
        this.tags=tags;
        this.sunCost = plantType.getSunCost();

        if (plantType.isMint()) {
            this.lifespanSeconds = -1f;
        }
    }

    @Override
    public Tile getTile() {
        return tile;
    }

    public Tile getDisplayTile() {
        return displayTile;
    }

    public void setDisplayTile(Tile displayTile) {
        this.displayTile = displayTile;
    }

    public PlantFoodEffect getPlantFoodEffect() {
        return plantFoodEffect;
    }

    public void addArmor(int armorValue) {
        this.armorPoints += armorValue;
    }

    public int getArmorPoints() {
        return armorPoints;
    }

    public boolean hasArmor() {
        return armorPoints > 0;
    }

    // آسیب واردشده به گیاه را اعمال و در صورت مرگ پردازش می‌کند
    public void takeDamage(int damage) {
        if (state != null && state == PlantState.DEAD) {
            return;
        }

        boolean armorBroke = false;
        if (this.armorPoints > 0) {
            if (damage >= this.armorPoints) {
                damage -= this.armorPoints;
                this.armorPoints = 0;
                armorBroke = true;
            } else {
                this.armorPoints -= damage;
                damage = 0;
            }
        }

        if (damage > 0) {
            this.hp -= damage;
        }

        if (this.hp <= 0) {
            return;
        }

        if (armorBroke && action != null) {
            action.onArmorBroken(this, null);
        }

        // فودافکت نباید با فلش HIT قطع شود؛ وگرنه انیمیشن plantfood نیمه می‌ماند و زره اعمال نمی‌شود
        if (this.state == PlantState.FOOD_EFFECTING) {
            return;
        }

        if (this.state != PlantState.HIT) {
            this.previousState = this.state;
        }
        this.state = PlantState.HIT;
        this.currentHitSeconds = 0;
    }
    public void dying() {
        die();
        this.state = PlantState.DEAD;

        if (CurrentGameData.getCurrentGameData() != null) {
            com.workshop.models.gameModels.CurrentGameData.getCurrentGameData().increasePlantsLost();
        }

        if (action != null) {
            action.onPlantDeath(this);
        }

        if (CurrentGameData.getCurrentGameData() != null
                && com.workshop.models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame() != null
                && com.workshop.models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame().getGameStrategy() != null) {
            com.workshop.models.gameModels.CurrentGameData.getCurrentGameData().getCurrGame().getGameStrategy().onPlantDying(this);
        }
    }

    public boolean hasFoodEffect() { return plantFoodEffect != null; }

    public void activateFoodEffect(float bonusDurationSeconds) {
        if (state == PlantState.DEAD || plantFoodEffect == null) return;
        plantFoodEffect.reset();
        if (bonusDurationSeconds > 0f) {
            plantFoodEffect.extendDuration(bonusDurationSeconds);
        }
        this.state = PlantState.FOOD_EFFECTING;
        postFoodEffectActivatedMessage();
    }

    private void postFoodEffectActivatedMessage() {
        String where = (tile != null) ? " at (" + tile.getCol() + ", " + tile.getRow() + ")" : "";
        com.workshop.models.gameModels.CurrentGameData.postMessage(
                "The food effect of " + plantType.getPlantName() + where + " was activated!");
    }

    public void onPlanted() {
        if (plantType == null || !plantType.isMint()) return;

        // مینت‌ها روی زمین intro پخش می‌کنند، هم‌خانواده‌ها فودافکت می‌گیرند، بعد ناپدید می‌شوند
        this.state = PlantState.INTRO;
        this.introSecondsRemaining = plantType.getMintIntroDurationSeconds();

        float bonusSeconds = (level >= 2) ? 1.0f : 0f; // was 10 ticks == 1 second
        applyMintEffectToFamily(bonusSeconds);

        if (level >= 4) {
            com.workshop.models.gameModels.CurrentGameData data = com.workshop.models.gameModels.CurrentGameData.getCurrentGameData();
            if (data != null) {
                for (PlantType plantType2 : PlantType.values()) {
                    if (!plantType2.isMint() && plantType2.getFamily() == plantType.getFamily()) {
                        data.getLastPlantingTimes().remove(plantType2.getPlantName());
                    }
                }
            }
        }
    }

    private void applyMintEffectToFamily(float bonusDurationSeconds) {
        com.workshop.models.gameModels.CurrentGameData data = com.workshop.models.gameModels.CurrentGameData.getCurrentGameData();
        if (data == null) return;
        for (Plant plant : new ArrayList<>(data.getPlants())) {
            if (plant == this || plant.getPlantType() == null) continue;
            if (plant.getPlantType().isMint()) continue;
            if (plant.getState() == PlantState.DEAD) continue;
            if (plant.getPlantType().getFamily() == this.plantType.getFamily()) {
                plant.activateFoodEffect(bonusDurationSeconds);
            }
        }
    }

    private void updateHit(float delta) {
        if (state == PlantState.HIT) {
            currentHitSeconds += delta;

            if (currentHitSeconds >= hitDurationSeconds) {
                if (previousState != null) {
                    state = previousState;
                } else {
                    state = PlantState.IDLE;
                }
                currentHitSeconds = 0f;
            }
        }
    }

    // هر فریم وضعیت کلی گیاه مثل افکت‌ها و اکشنش را بر اساس delta به‌روز می‌کند
    public void update(float delta) {
        ageSeconds += delta;
        if (lifespanSeconds > 0 && ageSeconds >= lifespanSeconds && state != PlantState.DEAD) {
            dying();
            return;
        }

        if (state != null && state == PlantState.DEAD) return;

        updateHit(delta);
        updateEffects(delta);

        if (hp <= 0 && !isMintPlayingLifetime()) {
            dying();
        }

        if (isActionBlocked()) {
            return;
        }

        updateStateAction(delta);
    }

    private boolean isActionBlocked() {
        return isFullyFrozen() || isCatCursed() || isOctopused();
    }

    private boolean isMintPlayingLifetime() {
        return plantType != null && plantType.isMint()
                && state != PlantState.DEAD;
    }

    // وضعیت و اکشن جاری گیاه را به‌روز می‌کند
    private void updateStateAction(float delta) {
        // شمارشِ معکوسِ انیمیشنِ ورودِ مینت‌ها؛ بعد از intro ناپدید می‌شوند (بدون idle/outro)
        if (this.state == PlantState.INTRO) {
            introSecondsRemaining -= delta;
            if (introSecondsRemaining <= 0f) {
                dying();
            }
            return;
        }

        // تور ایمنی: گیاهی که افکت غذایی ندارد (createFoodEffect=null) نباید در این حالت گیر کند؛
        // قبلاً چنین گیاهی برای همیشه در FOOD_EFFECTING می‌ماند چون هیچ‌کس حالت را برنگرداند
        if (this.state == PlantState.FOOD_EFFECTING && plantFoodEffect == null) {
            this.state = PlantState.IDLE;
        }
        if (this.state == PlantState.FOOD_EFFECTING && plantFoodEffect != null) {
            plantFoodEffect.update(this, delta);

            if (plantFoodEffect.isFinished()) {
                // برخی افکت‌ها (مثل HypnoShroomFoodEffect) ممکن است حینِ update() خودِ گیاه را
                // با dying() بکشند؛ در آن صورت نباید state دوباره به IDLE برگردد
                if (this.state != PlantState.DEAD) {
                    this.state = PlantState.IDLE;
                }
                plantFoodEffect.reset();
            }
        }
        else if (this.state == PlantState.HIT) {
            if (action instanceof com.workshop.models.gameModels.entities.plants.actions.TrapExplodeAction
                    || action instanceof com.workshop.models.gameModels.entities.plants.actions.ProduceSunAction
                    || action instanceof com.workshop.models.gameModels.entities.plants.actions.WallNutAction
                    || action instanceof com.workshop.models.gameModels.entities.plants.actions.SquashAction) {
                action.update(this, delta);
            }
        }
        else if (action != null) {
            action.update(this, delta);
        }
    }

    public List<Effect> getEffects() {
        return effects;
    }

    @Override
    public void addEffect(Effect effect) {
        if (effect != null && !effects.contains(effect)) {
            effects.add(effect);
        }
    }

    @Override
    public void removeEffect(Effect effect) {
        effects.remove(effect);
    }

    @Override
    protected void updateEffects(float delta) {
        if (effects != null) {
            for (int index = effects.size() - 1; index >= 0; index--) {
                effects.get(index).update(this, delta);
            }
        }
    }

    public PlantFrozen getFrozenEffect() {
        for (Effect effect : effects) {
            if (effect instanceof PlantFrozen) return (PlantFrozen) effect;
        }
        return null;
    }

    public boolean isCatCursed() {
        for (Effect effect : getEffects()) {
            if (effect instanceof com.workshop.models.gameModels.effects.CatCurse) return true;
        }
        return false;
    }

    public boolean isOctopused() {
        return getOctopusEffect() != null;
    }

    public Octopus getOctopusEffect() {
        for (Effect effect : getEffects()) {
            if (effect instanceof Octopus octopus) return octopus;
        }
        return null;
    }

    public void damageOctopus(int damage) {
        Octopus octopus = getOctopusEffect();
        if (octopus != null) {
            octopus.damage(this, damage);
        }
    }

    public boolean isFullyFrozen() {
        PlantFrozen frozen = getFrozenEffect();
        return frozen != null && frozen.isFullyFrozen();
    }

    public void increaseFreezeLevel() {
        if (hasTag(PlantTag.FIRE)) return;
        PlantFrozen frozen = getFrozenEffect();
        if (frozen == null) {
            frozen = new PlantFrozen();
            effects.add(frozen);
        }
        frozen.increaseLevel();
    }

    public PlantState getState() {
        return state;
    }

    public void setState(PlantState state) {
        this.state = state;
    }

    public List<PlantTag> getTags() {
        return tags;
    }

    public int getSunCost() {
        return sunCost;
    }

    public void setSunCost(int sunCost) {
        this.sunCost = sunCost;
    }

    public Spect getSpect() {
        return spect;
    }

    public boolean hasTag(PlantTag plantTag){
        return  tags.contains(plantTag);
    }

    public void setTile(Tile tile) {
        this.tile = tile;
        if (tile != null) {
            // قرارداد موقعیت مدل = مرکز تایل (۱۰۰ واحد به‌ازای هر تایل)، هم‌راستا با زامبی‌ها
            // و نت‌های بولینگ که با col*100 + 50 ساخته می‌شوند. تقسیم صحیح بر ۱۰۰ در
            // getRow/getColumn همچنان همان سطر/ستون را برمی‌گرداند، پس منطق بازی دست‌نخورده می‌ماند.
            this.position = new Vector2(tile.getCol() * 100 + 50, tile.getRow() * 100 + 50);
        }
    }

    public PlantAction getNormalAction() {
        return action;
    }

    public void activatePlantFood() {
        if (this.state != null && this.state == PlantState.DEAD) {
            return;
        }

        if (this.plantFoodEffect != null) {
            this.state = PlantState.FOOD_EFFECTING;
            postFoodEffectActivatedMessage();
        }
    }

    public PlantType getPlantType() {
        return plantType;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int newLevel) {
        if (newLevel <= this.level) {
            this.level = Math.max(1, newLevel);
            return;
        }
        for (int lv = this.level + 1; lv <= newLevel; lv++) {
            UpgradeSpec upgrade = (spect != null) ? spect.getUpgradeForLevel(lv) : defaultUpgradeSpec(lv);
            if (upgrade != null) {
                applyUpgradeSpec(upgrade);
            }
        }
        this.level = newLevel;
    }

    private UpgradeSpec defaultUpgradeSpec(int targetLevel) {
        if (plantType != null && plantType.isMint()) return null;
        UpgradeSpec spec = new UpgradeSpec();
        spec.level = targetLevel;
        spec.hpChg = Math.max(25, plantType.getFirstHp() / 2);
        spec.dmgChg = 10;
        if (targetLevel == 2 && this.action instanceof com.workshop.models.gameModels.entities.plants.actions.ProduceSunAction) {
            spec.intervalChg = -2;
        }
        return spec;
    }

    private void applyUpgradeSpec(UpgradeSpec upgrade) {
        if (upgrade.hpChg != 0) {
            this.hp += upgrade.hpChg;
        }
        if (upgrade.costChg != 0) {
            this.sunCost = Math.max(0, this.sunCost + upgrade.costChg);
        }
        if (upgrade.rechargeChg != 0) {
            this.rechargeModifier += upgrade.rechargeChg;
        }
        if (this.action != null) {
            this.action.applyLevelUpgrade(this, upgrade);
        }
    }

    public float getLifespanSeconds() {
        return lifespanSeconds;
    }

    public void setLifespanSeconds(float lifespanSeconds) {
        this.lifespanSeconds = lifespanSeconds;
    }

    public void addLifespanSeconds(float bonusSeconds) {
        if (this.lifespanSeconds > 0) {
            this.lifespanSeconds += bonusSeconds;
        }
    }

    public void addPlantFoodChanceBonus(int percent) {
        this.plantFoodChanceBonus += percent;
    }

    public PlantDTO toDTO() {
        PlantDTO dto = new PlantDTO();

        dto.plantType = this.plantType;
        dto.row = (this.tile != null) ? this.tile.getRow() : -1;
        dto.col = (this.tile != null) ? this.tile.getCol() : -1;

        dto.hp = this.getHp();
        dto.level = this.level;
        dto.state = this.state;
        dto.sunCost = this.sunCost;

        dto.ageSeconds = this.ageSeconds;
        dto.lifespanSeconds = this.lifespanSeconds;
        dto.rechargeModifier = this.rechargeModifier;
        dto.plantFoodChanceBonus = this.plantFoodChanceBonus;
        dto.armorPoints = this.armorPoints;

        return dto;
    }

    public int getSavedRow() {
        return savedRow;
    }

    public int getSavedCol() {
        return savedCol;
    }

    public void restoreFromDTO(PlantDTO dto) {
        this.savedRow = dto.row;
        this.savedCol = dto.col;
        this.state = dto.state;
        this.sunCost = dto.sunCost;
        this.ageSeconds = dto.ageSeconds;
        this.lifespanSeconds = dto.lifespanSeconds;
        this.rechargeModifier = dto.rechargeModifier;
        this.plantFoodChanceBonus = dto.plantFoodChanceBonus;
        this.armorPoints = dto.armorPoints;

        if (dto.level > 1) {
            this.setLevel(dto.level);
        }

        this.setHp(dto.hp);
    }
}
