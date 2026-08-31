package com.workshop.models.gameModels.enums;

import com.workshop.models.gameModels.entities.plants.foodEffects.*;

public enum PlantFoodEffectType {

    SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(3, 2); } },
    TWIN_SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(5, 2); } },
    SUN_SHROOM { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(4, 2); } },
    PRIMAL_SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(4, 2); } },
    GOLD_BLOOM { @Override public PlantFoodEffect createEffect() { return null; } },

    PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.PEA, 20, null); } },
    REPEATER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(90, 2,
            PlantProjectileType.PEA, 20, null); } },
    THREEPEATER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(90, 2,
            PlantProjectileType.THREE_PEA, 20, null); } },
    SNOW_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.SNOW_PEA, 20, null); } },
    ROTOBAGA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.DIAGONAL_PEA, 10, null); } },
    PEA_POD { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(5, 10,
            PlantProjectileType.PEA, 400, null); } },
    SPLIT_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.SPLIT_PEA, 20, null); } },
    CITRON { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(1, 10,
            PlantProjectileType.PLASMA, 2000, null); } },
    CAULIPOWER { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3,
            PlantProjectileType.MAGIC, 9999, 10); } },
    ELECTRIC_BLUEBERRY { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3,
            PlantProjectileType.LIGHTNING, 5000, 10); } },
    BOWLING_BULB { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(3, 10,
            PlantProjectileType.BULB_FOOD_EFFECT, 180, null); } },
    CACTUS { @Override public PlantFoodEffect createEffect() { return new PermanentBuffFoodEffect("PIERCE_UP", 10); } },
    FIRE_PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.FIRE_PEA, 40, null); } },
    STARFRUIT { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.STAR, 20, null); } },
    GOO_PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.POISON_PEA, 20, null); } },
    MEGA_GATLING_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(120, 1,
            PlantProjectileType.PEA, 20, null); } },
    SEA_SHROOM { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(30, 2,
            PlantProjectileType.SPORE, 20, null); } },
    PUFF_SHROOM { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(30, 2,
            PlantProjectileType.SPORE, 20, null); } },
    FUME_SHROOM { @Override public PlantFoodEffect createEffect() { return new KnockbackFoodEffect(150f, 5); } },

    CABBAGE_PULT { @Override public PlantFoodEffect createEffect() {
            return ArtilleryFoodEffect.randomFourOrFive(PlantProjectileType.CABBAGE, 40, 10); } },
    KERNEL_PULT { @Override public PlantFoodEffect createEffect() {
            return ArtilleryFoodEffect.allZombies(PlantProjectileType.KERNEL, 20, 10)
                    .withAlt(PlantProjectileType.BUTTER, 40, 25); } },
    MELON_PULT { @Override public PlantFoodEffect createEffect() {
            return ArtilleryFoodEffect.randomFourOrFive(PlantProjectileType.MELON, 80, 10); } },
    WINTER_MELON { @Override public PlantFoodEffect createEffect() {
            return ArtilleryFoodEffect.randomFourOrFive(PlantProjectileType.WINTER_MELON, 80, 10); } },
    PEPPER_PULT { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3,
            PlantProjectileType.PEPPER, 50, 10); } },

    POTATO_MINE { @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(2, 0.6f); } },
    PRIMAL_POTATO_MINE {
        @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(2, 0.53f); }
    },
    CHERRY_BOMB { @Override public PlantFoodEffect createEffect() { return null; } },
    SQUASH { @Override public PlantFoodEffect createEffect() { return new SquashFoodEffect(); } },
    GRAPESHOT { @Override public PlantFoodEffect createEffect() { return null; } },
    JALAPENO { @Override public PlantFoodEffect createEffect() { return null; } },
    DOOM_SHROOM { @Override public PlantFoodEffect createEffect() { return null; } },
    TANGLE_KELP { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3,
            PlantProjectileType.MAGIC, 9999, 10); } },
    ICEBERG_LETTUCE { @Override public PlantFoodEffect createEffect() { return new BoardWideDebuffFoodEffect("FREEZE",
            10); } },
    HYPNO_SHROOM { @Override public PlantFoodEffect createEffect() { return new HypnoShroomFoodEffect(10); } },

    BONK_CHOY { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(15, 1, 20); } },
    PHAT_BEET { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(30, 2, 2); } },
    CHOMPER { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3,
            PlantProjectileType.CHOMPER_BITE, 9999, 10); } },
    WASABI_WHIP { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(40, 1, 0.37f); } },
    KIWIBEAST { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(60, 2, 20); } },

    WALL_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 3); } },
    TALL_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(8000, 3); } },
    ENDURIAN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(3000, 3); } },
    GARLIC { @Override public PlantFoodEffect createEffect() { return new GarlicFoodEffect(); } },
    SWEET_POTATO { @Override public PlantFoodEffect createEffect() { return new SweetPotatoFoodEffect(); } },
    EXPLODE_O_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 10); } },
    PUMPKIN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 3); } },
    SUN_BEAN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(1000, 3); } },

    TORCHWOOD { @Override public PlantFoodEffect createEffect() { return new PermanentBuffFoodEffect("BLUE_FLAME",
            10); } },
    MAGNET_SHROOM { @Override public PlantFoodEffect createEffect() { return new MagnetFoodEffect(300, 10); } },
    CAT_TAIL { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2,
            PlantProjectileType.HOMING_SPIKE, 15, null); } },
    IMITATER { @Override public PlantFoodEffect createEffect() { return null; } },
    ICE_SHROOM { @Override public PlantFoodEffect createEffect() { return null; } },
    LILY_PAD { @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(4, 10); } },
    HOT_POTATO { @Override public PlantFoodEffect createEffect() { return null; } },
    GRAVE_BUSTER { @Override public PlantFoodEffect createEffect() { return null; } },

    ENLIGHTEN_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    APPEASE_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    ARMA_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    BOMBARD_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    ENFORCE_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    REINFORCE_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    ENCHANT_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    PIERCE_MINT { @Override public PlantFoodEffect createEffect() { return null; } },
    CAT_TAIL_MINT { @Override public PlantFoodEffect createEffect() { return null; } };

    public abstract PlantFoodEffect createEffect();
}
