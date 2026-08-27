package com.workshop.models.gameModels.enums;

import com.workshop.models.gameModels.entities.plants.actions.PlantAction;
import com.workshop.models.gameModels.entities.plants.foodEffects.PlantFoodEffect;

import java.util.List;

public enum PlantType {
    SUNFLOWER("Sunflower", PlantActionType.SUNFLOWER, PlantTagsMap.SUNFLOWER, PlantFoodEffectType.SUNFLOWER, 300, 50,
            24, 5),
    TWIN_SUNFLOWER("Twin Sunflower", PlantActionType.TWIN_SUNFLOWER, PlantTagsMap.TWIN_SUNFLOWER,
            PlantFoodEffectType.TWIN_SUNFLOWER, 300, 125, 24, 15),
    SUN_SHROOM("Sun-shroom", PlantActionType.SUN_SHROOM, PlantTagsMap.SUN_SHROOM, PlantFoodEffectType.SUN_SHROOM, 300,
            25, 24, 5),
    PRIMAL_SUNFLOWER("Primal Sunflower", PlantActionType.PRIMAL_SUNFLOWER, PlantTagsMap.PRIMAL_SUNFLOWER,
            PlantFoodEffectType.PRIMAL_SUNFLOWER, 300, 75, 24, 5),
    GOLD_BLOOM("Gold Bloom", PlantActionType.GOLD_BLOOM, PlantTagsMap.GOLD_BLOOM, PlantFoodEffectType.GOLD_BLOOM, 1, 0,
            0, 75),

    PEASHOOTER("Peashooter", PlantActionType.PEASHOOTER, PlantTagsMap.PEASHOOTER, PlantFoodEffectType.PEASHOOTER, 300,
            100, 1.5, 5),
    REPEATER("Repeater", PlantActionType.REPEATER, PlantTagsMap.REPEATER, PlantFoodEffectType.REPEATER, 300, 200, 1.5,
            5),
    THREEPEATER("Threepeater", PlantActionType.THREEPEATER, PlantTagsMap.THREEPEATER, PlantFoodEffectType.THREEPEATER,
            300, 300, 1.5, 5),
    SNOW_PEA("Snow Pea", PlantActionType.SNOW_PEA, PlantTagsMap.SNOW_PEA, PlantFoodEffectType.SNOW_PEA, 300, 150, 1.5,
            5),
    ROTOBAGA("Rotobaga", PlantActionType.ROTOBAGA, PlantTagsMap.ROTOBAGA, PlantFoodEffectType.ROTOBAGA, 300, 150, 1.5,
            5),
    PEA_POD("Pea Pod", PlantActionType.PEA_POD, PlantTagsMap.PEA_POD, PlantFoodEffectType.PEA_POD, 300, 125, 1.5, 5),
    SPLIT_PEA("Split Pea", PlantActionType.SPLIT_PEA, PlantTagsMap.SPLIT_PEA, PlantFoodEffectType.SPLIT_PEA, 300, 125,
            1.5, 5),
    CITRON("Citron", PlantActionType.CITRON, PlantTagsMap.CITRON, PlantFoodEffectType.CITRON, 300, 350, 9, 5),
    CAULIPOWER("Caulipower", PlantActionType.CAULIPOWER, PlantTagsMap.CAULIPOWER, PlantFoodEffectType.CAULIPOWER, 300,
            250, 12, 15),
    ELECTRIC_BLUEBERRY("Electric Blueberry", PlantActionType.ELECTRIC_BLUEBERRY, PlantTagsMap.ELECTRIC_BLUEBERRY,
            PlantFoodEffectType.ELECTRIC_BLUEBERRY, 300, 150, 12, 15),
    BOWLING_BULB("Bowling Bulb", PlantActionType.BOWLING_BULB, PlantTagsMap.BOWLING_BULB,
            PlantFoodEffectType.BOWLING_BULB, 300, 200, 2, 5),
    CACTUS("Cactus", PlantActionType.CACTUS, PlantTagsMap.CACTUS, PlantFoodEffectType.CACTUS, 300, 175, 1.5, 5),
    FIRE_PEASHOOTER("Fire Peashooter", PlantActionType.FIRE_PEASHOOTER, PlantTagsMap.FIRE_PEASHOOTER,
            PlantFoodEffectType.FIRE_PEASHOOTER, 300, 175, 1.5, 5),
    STARFRUIT("Starfruit", PlantActionType.STARFRUIT, PlantTagsMap.STARFRUIT, PlantFoodEffectType.STARFRUIT, 300, 150,
            1.5, 5),
    GOO_PEASHOOTER("Goo Peashooter", PlantActionType.GOO_PEASHOOTER, PlantTagsMap.GOO_PEASHOOTER,
            PlantFoodEffectType.GOO_PEASHOOTER, 300, 125, 1.5, 5),
    MEGA_GATLING_PEA("Mega Gatling Pea", PlantActionType.MEGA_GATLING_PEA, PlantTagsMap.MEGA_GATLING_PEA,
            PlantFoodEffectType.MEGA_GATLING_PEA, 300, 400, 1.5, 5),
    SEA_SHROOM("Sea-shroom", PlantActionType.SEA_SHROOM, PlantTagsMap.SEA_SHROOM, PlantFoodEffectType.SEA_SHROOM, 300,
            0, 1.5, 15),
    PUFF_SHROOM("Puff-shroom", PlantActionType.PUFF_SHROOM, PlantTagsMap.PUFF_SHROOM, PlantFoodEffectType.PUFF_SHROOM,
            300, 0, 1.5, 5),
    FUME_SHROOM("Fume-shroom", PlantActionType.FUME_SHROOM, PlantTagsMap.FUME_SHROOM, PlantFoodEffectType.FUME_SHROOM,
            300, 125, 1.5, 5),

    CABBAGE_PULT("Cabbage-pult", PlantActionType.CABBAGE_PULT, PlantTagsMap.CABBAGE_PULT,
            PlantFoodEffectType.CABBAGE_PULT, 300, 100, 2.9, 5),
    KERNEL_PULT("Kernel-pult", PlantActionType.KERNEL_PULT, PlantTagsMap.KERNEL_PULT, PlantFoodEffectType.KERNEL_PULT,
            300, 100, 2.9, 5),
    MELON_PULT("Melon-pult", PlantActionType.MELON_PULT, PlantTagsMap.MELON_PULT, PlantFoodEffectType.MELON_PULT, 300,
            325, 2.9, 5),
    WINTER_MELON("Winter Melon", PlantActionType.WINTER_MELON, PlantTagsMap.WINTER_MELON,
            PlantFoodEffectType.WINTER_MELON, 300, 500, 2.9, 5),
    PEPPER_PULT("Pepper-pult", PlantActionType.PEPPER_PULT, PlantTagsMap.PEPPER_PULT, PlantFoodEffectType.PEPPER_PULT,
            300, 200, 2.9, 5),

    POTATO_MINE("Potato Mine", PlantActionType.POTATO_MINE, PlantTagsMap.POTATO_MINE, PlantFoodEffectType.POTATO_MINE,
            300, 25, -1, 25),
    PRIMAL_POTATO_MINE("Primal Potato Mine", PlantActionType.PRIMAL_POTATO_MINE, PlantTagsMap.PRIMAL_POTATO_MINE,
            PlantFoodEffectType.PRIMAL_POTATO_MINE, 300, 50, -1, 5),
    CHERRY_BOMB("Cherry Bomb", PlantActionType.CHERRY_BOMB, PlantTagsMap.CHERRY_BOMB, PlantFoodEffectType.CHERRY_BOMB,
            300, 150, -1, 35),
    SQUASH("Squash", PlantActionType.SQUASH, PlantTagsMap.SQUASH, PlantFoodEffectType.SQUASH, 300, 50, -1, 20),
    GRAPESHOT("Grapeshot", PlantActionType.GRAPESHOT, PlantTagsMap.GRAPESHOT, PlantFoodEffectType.GRAPESHOT, 1, 150, -1,
            35),
    JALAPENO("Jalapeno", PlantActionType.JALAPENO, PlantTagsMap.JALAPENO, PlantFoodEffectType.JALAPENO, 1, 125, -1, 35),
    DOOM_SHROOM("Doom-shroom", PlantActionType.DOOM_SHROOM, PlantTagsMap.DOOM_SHROOM, PlantFoodEffectType.DOOM_SHROOM,
            1, 125, -1, 15),
    TANGLE_KELP("Tangle Kelp", PlantActionType.TANGLE_KELP, PlantTagsMap.TANGLE_KELP, PlantFoodEffectType.TANGLE_KELP,
            300, 25, -1, 15),
    ICEBERG_LETTUCE("Iceberg Lettuce", PlantActionType.ICEBERG_LETTUCE, PlantTagsMap.ICEBERG_LETTUCE,
            PlantFoodEffectType.ICEBERG_LETTUCE, 300, 0, -1, 20),

    BONK_CHOY("Bonk Choy", PlantActionType.BONK_CHOY, PlantTagsMap.BONK_CHOY, PlantFoodEffectType.BONK_CHOY, 300, 150,
            0.25, 5),
    PHAT_BEET("Phat Beet", PlantActionType.PHAT_BEET, PlantTagsMap.PHAT_BEET, PlantFoodEffectType.PHAT_BEET, 300, 150,
            2, 5),
    CHOMPER("Chomper", PlantActionType.CHOMPER, PlantTagsMap.CHOMPER, PlantFoodEffectType.CHOMPER, 300, 150, 40, 5),
    WASABI_WHIP("Wasabi Whip", PlantActionType.WASABI_WHIP, PlantTagsMap.WASABI_WHIP, PlantFoodEffectType.WASABI_WHIP,
            300, 150, 2, 5),
    KIWIBEAST("Kiwibeast", PlantActionType.KIWIBEAST, PlantTagsMap.KIWIBEAST, PlantFoodEffectType.KIWIBEAST, 300, 175,
            2, 5),

    WALL_NUT("Wall-nut", PlantActionType.WALL_NUT, PlantTagsMap.WALL_NUT, PlantFoodEffectType.WALL_NUT, 4000, 50, -1,
            20),
    TALL_NUT("Tall-nut", PlantActionType.TALL_NUT, PlantTagsMap.TALL_NUT, PlantFoodEffectType.TALL_NUT, 8000, 125, -1,
            20),
    ENDURIAN("Endurian", PlantActionType.ENDURIAN, PlantTagsMap.ENDURIAN, PlantFoodEffectType.ENDURIAN, 3000, 100, -1,
            15),
    GARLIC("Garlic", PlantActionType.GARLIC, PlantTagsMap.GARLIC, PlantFoodEffectType.GARLIC, 300, 50, -1, 20),
    SWEET_POTATO("Sweet Potato", PlantActionType.SWEET_POTATO, PlantTagsMap.SWEET_POTATO,
            PlantFoodEffectType.SWEET_POTATO, 3000, 150, -1, 20),
    EXPLODE_O_NUT("Explode-o-nut", PlantActionType.EXPLODE_O_NUT, PlantTagsMap.EXPLODE_O_NUT,
            PlantFoodEffectType.EXPLODE_O_NUT, 4000, 50, -1, 20),
    PUMPKIN("Pumpkin", PlantActionType.PUMPKIN, PlantTagsMap.PUMPKIN, PlantFoodEffectType.PUMPKIN, 4000, 150, -1, 20),
    SUN_BEAN("Sun Bean", PlantActionType.SUN_BEAN, PlantTagsMap.SUN_BEAN, PlantFoodEffectType.SUN_BEAN, 1000, 50, -1,
            20),

    TORCHWOOD("Torchwood", PlantActionType.TORCHWOOD, PlantTagsMap.TORCHWOOD, PlantFoodEffectType.TORCHWOOD, 300, 175,
            -1, 5),
    MAGNET_SHROOM("Magnet-shroom", PlantActionType.MAGNET_SHROOM, PlantTagsMap.MAGNET_SHROOM,
            PlantFoodEffectType.MAGNET_SHROOM, 300, 100, 10, 15),
    HYPNO_SHROOM("Hypno-shroom", PlantActionType.HYPNO_SHROOM, PlantTagsMap.HYPNO_SHROOM,
            PlantFoodEffectType.HYPNO_SHROOM, 300, 125, -1, 20),
    CAT_TAIL("Cat-tail", PlantActionType.CAT_TAIL, PlantTagsMap.CAT_TAIL, PlantFoodEffectType.CAT_TAIL, 300, 175, 1.5,
            20),
    IMITATER("Imitater", PlantActionType.IMITATER, PlantTagsMap.IMITATER, PlantFoodEffectType.IMITATER, 0, 0, -1, 0),
    ICE_SHROOM("Ice-shroom", PlantActionType.ICE_SHROOM, PlantTagsMap.ICE_SHROOM, PlantFoodEffectType.ICE_SHROOM, 1, 75,
            -1, 50),
    LILY_PAD("Lily Pad", PlantActionType.LILY_PAD, PlantTagsMap.LILY_PAD, PlantFoodEffectType.LILY_PAD, 300, 25, -1, 5),
    HOT_POTATO("Hot Potato", PlantActionType.HOT_POTATO, PlantTagsMap.HOT_POTATO, PlantFoodEffectType.HOT_POTATO, 300,
            0, -1, 5),
    GRAVE_BUSTER("Grave Buster", PlantActionType.GRAVE_BUSTER, PlantTagsMap.GRAVE_BUSTER,
            PlantFoodEffectType.GRAVE_BUSTER, 300, 0, -1, 10),

    ENLIGHTEN_MINT("Enlighten-mint", PlantActionType.ENLIGHTEN_MINT, PlantTagsMap.ENLIGHTEN_MINT,
            PlantFoodEffectType.ENLIGHTEN_MINT, 0, 0, -1, 85),
    APPEASE_MINT("Appease-mint", PlantActionType.APPEASE_MINT, PlantTagsMap.APPEASE_MINT,
            PlantFoodEffectType.APPEASE_MINT, 0, 0, -1, 85),
    ARMA_MINT("Arma-mint", PlantActionType.ARMA_MINT, PlantTagsMap.ARMA_MINT, PlantFoodEffectType.ARMA_MINT, 0, 0, -1,
            85),
    BOMBARD_MINT("Bombard-mint", PlantActionType.BOMBARD_MINT, PlantTagsMap.BOMBARD_MINT,
            PlantFoodEffectType.BOMBARD_MINT, 0, 0, -1, 85),
    ENFORCE_MINT("Enforce-mint", PlantActionType.ENFORCE_MINT, PlantTagsMap.ENFORCE_MINT,
            PlantFoodEffectType.ENFORCE_MINT, 0, 0, -1, 85),
    REINFORCE_MINT("Reinforce-mint", PlantActionType.REINFORCE_MINT, PlantTagsMap.REINFORCE_MINT,
            PlantFoodEffectType.REINFORCE_MINT, 0, 0, -1, 85),
    ENCHANT_MINT("Enchant-mint", PlantActionType.ENCHANT_MINT, PlantTagsMap.ENCHANT_MINT,
            PlantFoodEffectType.ENCHANT_MINT, 0, 0, -1, 85),
    PIERCE_MINT("Pierce-mint", PlantActionType.PIERCE_MINT, PlantTagsMap.PIERCE_MINT, PlantFoodEffectType.PIERCE_MINT,
            0, 0, -1, 85),
    CAT_TAIL_MINT("catTail-mint", PlantActionType.CAT_TAIL_MINT, PlantTagsMap.CAT_TAIL_MINT,
            PlantFoodEffectType.CAT_TAIL_MINT, 0, 0, -1, 85);

    private final String plantName;
    private final PlantActionType actionType;
    private final PlantTagsMap tagsMap;
    private final PlantFoodEffectType foodEffectType;
    private final int firstHp;
    private final int sunCost;
    private final double actionIntervalSeconds;
    private final double rechargeSeconds;

    PlantType(String plantName, PlantActionType actionType, PlantTagsMap tagsMap, PlantFoodEffectType foodEffectType,
              int firstHp, int sunCost, double actionIntervalSeconds, double rechargeSeconds) {
        this.plantName = plantName;
        this.actionType = actionType;
        this.tagsMap = tagsMap;
        this.foodEffectType = foodEffectType;
        this.firstHp = firstHp;
        this.sunCost = sunCost;
        this.actionIntervalSeconds = actionIntervalSeconds;
        this.rechargeSeconds = rechargeSeconds;
    }

    public String getPlantName() {
        return plantName;
    }

    public int getFirstHp() {
        return firstHp;
    }

    public int getSunCost() {
        return sunCost;
    }

    public double getRechargeSeconds() {
        return rechargeSeconds;
    }


    public PlantAction createAction() {
        return actionType.createAction();
    }

    public List<PlantTag> getTags() {
        return tagsMap.getTags();
    }

    public PlantFoodEffect createFoodEffect() {
        return foodEffectType.createEffect();
    }

    public static PlantType fromString(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        for (PlantType type : PlantType.values()) {
            if (type.plantName.equalsIgnoreCase(name.trim())) {
                return type;
            }
        }
        return null;
    }

    // خانواده‌ی این نوع گیاه را برمی‌گرداند
    public PlantCategory getFamily() {
        switch (this) {
            case SUNFLOWER: case TWIN_SUNFLOWER: case SUN_SHROOM: case PRIMAL_SUNFLOWER: case GOLD_BLOOM:
            case ENLIGHTEN_MINT:
                return PlantCategory.SUN_PRODUCER;
            case PEASHOOTER: case REPEATER: case THREEPEATER: case SNOW_PEA: case ROTOBAGA:
            case PEA_POD: case SPLIT_PEA: case CITRON: case BOWLING_BULB: case FIRE_PEASHOOTER:
            case STARFRUIT: case GOO_PEASHOOTER: case MEGA_GATLING_PEA: case SEA_SHROOM: case PUFF_SHROOM:
            case APPEASE_MINT:
                return PlantCategory.SHOOTER;
            case CAULIPOWER: case ELECTRIC_BLUEBERRY: case MAGNET_SHROOM: case CAT_TAIL:
            case CAT_TAIL_MINT:
                return PlantCategory.HOMING;
            case CACTUS: case FUME_SHROOM:
            case PIERCE_MINT:
                return PlantCategory.STRIKE_THROUGH;
            case CABBAGE_PULT: case KERNEL_PULT: case MELON_PULT: case WINTER_MELON: case PEPPER_PULT:
            case ARMA_MINT:
                return PlantCategory.LOBBER;
            case POTATO_MINE: case PRIMAL_POTATO_MINE: case CHERRY_BOMB: case SQUASH: case GRAPESHOT:
            case JALAPENO: case DOOM_SHROOM: case TANGLE_KELP: case ICEBERG_LETTUCE: case ICE_SHROOM:
            case HOT_POTATO: case GRAVE_BUSTER:
            case BOMBARD_MINT:
                return PlantCategory.EXPLOSIVE;
            case BONK_CHOY: case PHAT_BEET: case CHOMPER: case WASABI_WHIP: case KIWIBEAST:
            case ENFORCE_MINT:
                return PlantCategory.MELEE;
            case WALL_NUT: case TALL_NUT: case ENDURIAN: case GARLIC: case SWEET_POTATO:
            case EXPLODE_O_NUT: case PUMPKIN: case SUN_BEAN:
            case REINFORCE_MINT:
                return PlantCategory.WALL_NUT;
            default:
                return PlantCategory.MODIFIER;
        }
    }

    public boolean isMint() {
        switch (this) {
            case ENLIGHTEN_MINT: case APPEASE_MINT: case ARMA_MINT: case BOMBARD_MINT: case ENFORCE_MINT:
            case REINFORCE_MINT: case ENCHANT_MINT: case PIERCE_MINT: case CAT_TAIL_MINT:
                return true;
            default:
                return false;
        }
    }

    // مدت انیمیشن intro هر مینت (ثانیه) — چون طول کلیپ PAM بین مینت‌ها فرق دارد، این‌جا جدا تنظیم شود
    public float getMintIntroDurationSeconds() {
        switch (this) {
            case ENLIGHTEN_MINT: return 3.27f;
            case APPEASE_MINT: return 2.23f;
            case ARMA_MINT: return 2.97f;
            case BOMBARD_MINT: return 1.17f;
            case ENFORCE_MINT: return 2.83f;
            case REINFORCE_MINT: return 1.97f;
            case ENCHANT_MINT: return 1.8f;
            case PIERCE_MINT: return 3.33f;
            case CAT_TAIL_MINT: return 1.47f;
            default: return 1.7f;
        }
    }
}
