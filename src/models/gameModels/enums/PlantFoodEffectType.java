package models.gameModels.enums;

import models.gameModels.entities.plants.foodEffects.*;

public enum PlantFoodEffectType {

    // تولیدکنندگان خورشید
    SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(3, 10); } },
    TWIN_SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(5, 10); } },
    SUN_SHROOM { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(4, 10); } },
    PRIMAL_SUNFLOWER { @Override public PlantFoodEffect createEffect() { return new BurstSunFoodEffect(4, 10); } },
    GOLD_BLOOM { @Override public PlantFoodEffect createEffect() { return null; } },

    // شلیک‌کننده‌ها (Gatling/Shooters)
    PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.PEA, 20, null); } },
    REPEATER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(90, 2, PlantProjectileType.PEA, 20, null); } },
    THREEPEATER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(90, 2, PlantProjectileType.THREE_PEA, 20, null); } },
    SNOW_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.SNOW_PEA, 20, null); } },
    ROTOBAGA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.DIAGONAL_PEA, 10, null); } },
    PEA_POD { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(5, 10, PlantProjectileType.PEA, 400, null); } },
    SPLIT_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.SPLIT_PEA, 20, null); } },
    CITRON { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(1, 10, PlantProjectileType.PLASMA, 2000, null); } },
    CAULIPOWER { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3, PlantProjectileType.MAGIC, 9999, 10); } },
    ELECTRIC_BLUEBERRY { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3, PlantProjectileType.LIGHTNING, 5000, 10); } },
    BOWLING_BULB { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(3, 10, PlantProjectileType.BULB, 180, null); } },
    CACTUS { @Override public PlantFoodEffect createEffect() { return new PermanentBuffFoodEffect("PIERCE_UP", 10); } },
    FIRE_PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.FIRE_PEA, 40, null); } },
    STARFRUIT { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.STAR, 20, null); } },
    GOO_PEASHOOTER { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.POISON_PEA, 20, null); } },
    MEGA_GATLING_PEA { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(120, 1, PlantProjectileType.PEA, 20, null); } },
    SEA_SHROOM { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(30, 2, PlantProjectileType.SPORE, 20, null); } },
    PUFF_SHROOM { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(30, 2, PlantProjectileType.SPORE, 20, null); } },
    FUME_SHROOM { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(30, 2, PlantProjectileType.FUME, 20, null); } },

    // پرتاب‌کننده‌ها (Lobbers)
    CABBAGE_PULT { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(5, PlantProjectileType.CABBAGE, 40, 10); } },
    KERNEL_PULT { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(5, PlantProjectileType.KERNEL, 40, 10); } },
    MELON_PULT { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(5, PlantProjectileType.MELON, 80, 10); } },
    WINTER_MELON { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(5, PlantProjectileType.WINTER_MELON, 80, 10); } },
    PEPPER_PULT { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(5, PlantProjectileType.PEPPER, 50, 10); } },

    // تله‌ها و انفجاری‌ها
    POTATO_MINE { @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(2, 10); } },
    PRIMAL_POTATO_MINE { @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(2, 10); } },
    CHERRY_BOMB { @Override public PlantFoodEffect createEffect() { return null; } },
    SQUASH { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(2, PlantProjectileType.CABBAGE, 1800, 10); } },
    GRAPESHOT { @Override public PlantFoodEffect createEffect() { return null; } },
    JALAPENO { @Override public PlantFoodEffect createEffect() { return null; } },
    DOOM_SHROOM { @Override public PlantFoodEffect createEffect() { return null; } },
    TANGLE_KELP { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3, PlantProjectileType.MAGIC, 9999, 10); } },
    ICEBERG_LETTUCE { @Override public PlantFoodEffect createEffect() { return new BoardWideDebuffFoodEffect("FREEZE", 10); } },
    HYPNO_SHROOM { @Override public PlantFoodEffect createEffect() { return new PermanentBuffFoodEffect("GARGANTUAR", 10); } },

    // درگیرشونده‌ها (Melee)
    BONK_CHOY { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(15, 1, 20); } },
    PHAT_BEET { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(30, 2, 20); } },
    CHOMPER { @Override public PlantFoodEffect createEffect() { return new ArtilleryFoodEffect(3, PlantProjectileType.MAGIC, 9999, 10); } },
    WASABI_WHIP { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(40, 1, 20); } },
    KIWIBEAST { @Override public PlantFoodEffect createEffect() { return new AreaDamageFoodEffect(60, 2, 20); } },

    // دیوارهای دفاعی
    WALL_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 10); } },
    TALL_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(8000, 10); } },
    ENDURIAN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(3000, 10); } },
    GARLIC { @Override public PlantFoodEffect createEffect() { return new GarlicFoodEffect(4000, 10, 10); } },
    SWEET_POTATO { @Override public PlantFoodEffect createEffect() { return new GarlicFoodEffect(4000, 10, 10); } },
    EXPLODE_O_NUT { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 10); } },
    PUMPKIN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(4000, 10); } },
    SUN_BEAN { @Override public PlantFoodEffect createEffect() { return new ArmorFoodEffect(1000, 10); } },

    // تغییردهنده‌ها
    TORCHWOOD { @Override public PlantFoodEffect createEffect() { return new PermanentBuffFoodEffect("BLUE_FLAME", 10); } },
    MAGNET_SHROOM { @Override public PlantFoodEffect createEffect() { return new MagnetFoodEffect(300, 10); } },
    CAT_TAIL { @Override public PlantFoodEffect createEffect() { return new GatlingShootFoodEffect(60, 2, PlantProjectileType.HOMING_SPIKE, 15, null); } },
    IMITATER { @Override public PlantFoodEffect createEffect() { return null; } },
    ICE_SHROOM { @Override public PlantFoodEffect createEffect() { return null; } },
    LILY_PAD { @Override public PlantFoodEffect createEffect() { return new ClonePlantFoodEffect(4, 10); } },
    HOT_POTATO { @Override public PlantFoodEffect createEffect() { return null; } },
    GRAVE_BUSTER { @Override public PlantFoodEffect createEffect() { return null; } },

    // نعناها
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