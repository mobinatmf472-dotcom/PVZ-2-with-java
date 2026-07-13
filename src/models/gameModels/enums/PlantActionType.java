package models.gameModels.enums;

import models.gameModels.entities.plants.actions.*;

public enum PlantActionType {

    SUNFLOWER { @Override public PlantAction createAction() { return new ProduceSunAction(50, 240, 10, false); } },
    TWIN_SUNFLOWER { @Override public PlantAction createAction() { return new ProduceSunAction(100, 240, 10, false); } },
    SUN_SHROOM { @Override public PlantAction createAction() { return new ProduceSunAction(25, 240, 10, true); } },
    PRIMAL_SUNFLOWER { @Override public PlantAction createAction() { return new ProduceSunAction(75, 240, 10, false); } },
    GOLD_BLOOM { @Override public PlantAction createAction() { return new ProduceSunAction(375, 0, 10, false); } },

    PEASHOOTER { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.PEA, 20); } },
    REPEATER { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.PEA, 20, 2, 5); } },
    THREEPEATER { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.THREE_PEA, 20); } },
    SNOW_PEA { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.SNOW_PEA, 20); } },
    ROTOBAGA { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.DIAGONAL_PEA, 30); } },
    PEA_POD { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.PEA, 20); } },
    SPLIT_PEA { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.SPLIT_PEA, 20, 2, 5); } },
    CITRON { @Override public PlantAction createAction() { return new ShootAction(90, 10, PlantProjectileType.PLASMA, 800); } },
    CAULIPOWER { @Override public PlantAction createAction() { return new ShootAction(120, 10, PlantProjectileType.MAGIC, 9999); } },
    ELECTRIC_BLUEBERRY { @Override public PlantAction createAction() { return new ShootAction(120, 10, PlantProjectileType.LIGHTNING, 5000); } },
    BOWLING_BULB { @Override public PlantAction createAction() { return new ShootAction(20, 5, PlantProjectileType.BULB, 40); } },
    CACTUS { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.SPIKE, 30); } },
    FIRE_PEASHOOTER { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.FIRE_PEA, 40); } },
    STARFRUIT { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.STAR, 20); } },
    GOO_PEASHOOTER { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.POISON_PEA, 20); } },
    MEGA_GATLING_PEA { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.PEA, 20, 4, 3); } },
    SEA_SHROOM { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.SPORE, 20); } },
    PUFF_SHROOM { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.SPORE, 20); } },
    FUME_SHROOM { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.FUME, 20); } },

    CABBAGE_PULT { @Override public PlantAction createAction() { return new ShootAction(29, 10, PlantProjectileType.CABBAGE, 40); } },
    KERNEL_PULT { @Override public PlantAction createAction() { return new ShootAction(29, 10, PlantProjectileType.KERNEL, 20,PlantProjectileType.BUTTER,0,25); } },
    MELON_PULT { @Override public PlantAction createAction() { return new ShootAction(29, 10, PlantProjectileType.MELON, 80); } },
    WINTER_MELON { @Override public PlantAction createAction() { return new ShootAction(29, 10, PlantProjectileType.WINTER_MELON, 80); } },
    PEPPER_PULT { @Override public PlantAction createAction() { return new ShootAction(29, 10, PlantProjectileType.PEPPER, 50); } },

    POTATO_MINE { @Override public PlantAction createAction() { return new TrapExplodeAction(1800, 150, 10, ExplosionPattern.SINGLE_TILE); } },
    PRIMAL_POTATO_MINE { @Override public PlantAction createAction() { return new TrapExplodeAction(2400, 50, 10, ExplosionPattern.AREA_3X3); } },
    CHERRY_BOMB { @Override public PlantAction createAction() { return new InstantExplodeAction(1800, 10, ExplosionPattern.AREA_3X3); } },
    SQUASH { @Override public PlantAction createAction() { return new TrapExplodeAction(1800, 0, 10, ExplosionPattern.SINGLE_TILE); } },
    GRAPESHOT { @Override public PlantAction createAction() { return new InstantExplodeAction(1800, 10, ExplosionPattern.AREA_3X3); } },
    JALAPENO { @Override public PlantAction createAction() { return new InstantExplodeAction(1800, 10, ExplosionPattern.ROW); } },
    DOOM_SHROOM { @Override public PlantAction createAction() { return new InstantExplodeAction(1800, 10, ExplosionPattern.WHOLE_BOARD); } },
    TANGLE_KELP { @Override public PlantAction createAction() { return new TrapExplodeAction(9999, 0, 10, ExplosionPattern.SINGLE_TILE, 1); } },
    ICEBERG_LETTUCE { @Override public PlantAction createAction() { return new TrapExplodeAction(0, 0, 10, ExplosionPattern.SINGLE_TILE, TrapExplodeAction.TrapSpecial.FREEZE_ZOMBIE); } },
    HYPNO_SHROOM { @Override public PlantAction createAction() { return new TrapExplodeAction(0, 0, 10, ExplosionPattern.SINGLE_TILE, TrapExplodeAction.TrapSpecial.HYPNOTIZE); } },

    BONK_CHOY { @Override public PlantAction createAction() { return new MeleeAction(15, 3, 2, MeleeAction.MeleeTargetPattern.FRONT_AND_BACK); } },
    PHAT_BEET { @Override public PlantAction createAction() { return new MeleeAction(15, 20, 5, MeleeAction.MeleeTargetPattern.AREA_3X3); } },
    CHOMPER { @Override public PlantAction createAction() { return new MeleeAction(9999, 400, 10, MeleeAction.MeleeTargetPattern.FRONT_ONLY); } },
    WASABI_WHIP { @Override public PlantAction createAction() { return new MeleeAction(40, 20, 5, MeleeAction.MeleeTargetPattern.FRONT_AND_BACK).withWarming(); } },
    KIWIBEAST { @Override public PlantAction createAction() { return new MeleeAction(15, 20, 5, MeleeAction.MeleeTargetPattern.AREA_3X3, true); } },

    WALL_NUT { @Override public PlantAction createAction() { return null; } },
    TALL_NUT { @Override public PlantAction createAction() { return null; } },
    ENDURIAN { @Override public PlantAction createAction() { return new WallNutAction(WallNutAction.ReactionType.REFLECT_DAMAGE, 20, 5); } },
    GARLIC { @Override public PlantAction createAction() { return new WallNutAction(WallNutAction.ReactionType.SHIFT_LANE, 0, 5); } },
    SWEET_POTATO { @Override public PlantAction createAction() { return new WallNutAction(WallNutAction.ReactionType.ATTRACT_ZOMBIES, 2, 10); } },
    EXPLODE_O_NUT { @Override public PlantAction createAction() { return new WallNutAction(WallNutAction.ReactionType.EXPLODE_ON_DEATH, 1800, 5); } },
    PUMPKIN { @Override public PlantAction createAction() { return null; } },
    SUN_BEAN { @Override public PlantAction createAction() { return new WallNutAction(WallNutAction.ReactionType.DROP_SUN, 5, 5); } },

    TORCHWOOD { @Override public PlantAction createAction() { return new TorchwoodAction(); } },
    MAGNET_SHROOM { @Override public PlantAction createAction() { return new ShootAction(100, 10, PlantProjectileType.MAGIC, 0); } },
    CAT_TAIL { @Override public PlantAction createAction() { return new ShootAction(15, 5, PlantProjectileType.HOMING_SPIKE, 15); } },
    IMITATER { @Override public PlantAction createAction() { return null; } },
    ICE_SHROOM { @Override public PlantAction createAction() { return new InstantExplodeAction(0, 10, ExplosionPattern.WHOLE_BOARD, InstantExplodeAction.ExplosionSpecial.FREEZE_ZOMBIES); } },
    LILY_PAD { @Override public PlantAction createAction() { return null; } },
    HOT_POTATO { @Override public PlantAction createAction() { return new InstantExplodeAction(0, 10, ExplosionPattern.SINGLE_TILE, InstantExplodeAction.ExplosionSpecial.THAW_PLANTS); } },
    GRAVE_BUSTER { @Override public PlantAction createAction() { return new InstantExplodeAction(9999, 40, ExplosionPattern.SINGLE_TILE, InstantExplodeAction.ExplosionSpecial.DESTROY_GRAVE); } },

    // خانواده Mint ها
    ENLIGHTEN_MINT { @Override public PlantAction createAction() { return null; } },
    APPEASE_MINT { @Override public PlantAction createAction() { return null; } },
    ARMA_MINT { @Override public PlantAction createAction() { return null; } },
    BOMBARD_MINT { @Override public PlantAction createAction() { return null; } },
    ENFORCE_MINT { @Override public PlantAction createAction() { return null; } },
    REINFORCE_MINT { @Override public PlantAction createAction() { return null; } },
    ENCHANT_MINT { @Override public PlantAction createAction() { return null; } },
    PIERCE_MINT { @Override public PlantAction createAction() { return null; } },
    CAT_TAIL_MINT { @Override public PlantAction createAction() { return null; } };

    public abstract PlantAction createAction();
}