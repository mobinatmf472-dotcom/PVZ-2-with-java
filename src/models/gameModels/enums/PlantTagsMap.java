package models.gameModels.enums;

import java.util.List;

public enum PlantTagsMap {
    SUNFLOWER(List.of(PlantTag.DAY)),
    TWIN_SUNFLOWER(List.of(PlantTag.DAY)),
    SUN_SHROOM(List.of(PlantTag.SHOORM, PlantTag.WARM_UP, PlantTag.NIGHT)),
    PRIMAL_SUNFLOWER(List.of()),
    GOLD_BLOOM(List.of()),
    PEASHOOTER(List.of(PlantTag.PEA)),
    REPEATER(List.of(PlantTag.PEA)),
    THREEPEATER(List.of(PlantTag.PEA)),
    SNOW_PEA(List.of(PlantTag.PEA, PlantTag.ICE)),
    ROTOBAGA(List.of()),
    PEA_POD(List.of(PlantTag.PEA, PlantTag.STACK)),
    SPLIT_PEA(List.of(PlantTag.PEA)),
    CITRON(List.of(PlantTag.CHARGE)),
    CAULIPOWER(List.of(PlantTag.MAGIC, PlantTag.CHARGE)),
    ELECTRIC_BLUEBERRY(List.of(PlantTag.CHARGE)),
    BOWLING_BULB(List.of(PlantTag.CHARGE)),
    CACTUS(List.of()),
    FIRE_PEASHOOTER(List.of(PlantTag.FIRE, PlantTag.PEA)),
    STARFRUIT(List.of()),
    GOO_PEASHOOTER(List.of(PlantTag.POISON)),
    MEGA_GATLING_PEA(List.of(PlantTag.PEA)),
    SEA_SHROOM(List.of(PlantTag.SHOORM, PlantTag.NIGHT, PlantTag.WATER)), // aquatic: planted directly on water (doc)
    PUFF_SHROOM(List.of(PlantTag.SHOORM, PlantTag.NIGHT)),
    FUME_SHROOM(List.of(PlantTag.SHOORM, PlantTag.NIGHT)),
    CABBAGE_PULT(List.of()),
    KERNEL_PULT(List.of()),
    MELON_PULT(List.of()),
    WINTER_MELON(List.of(PlantTag.ICE)),
    PEPPER_PULT(List.of(PlantTag.FIRE)),
    POTATO_MINE(List.of(PlantTag.CHARGE, PlantTag.TRAP)),
    PRIMAL_POTATO_MINE(List.of(PlantTag.CHARGE, PlantTag.TRAP)),
    CHERRY_BOMB(List.of()),
    SQUASH(List.of(PlantTag.TRAP)),
    GRAPESHOT(List.of()),
    JALAPENO(List.of(PlantTag.FIRE)),
    DOOM_SHROOM(List.of(PlantTag.SHOORM)),
    TANGLE_KELP(List.of(PlantTag.WATER, PlantTag.TRAP)),
    ICEBERG_LETTUCE(List.of(PlantTag.ICE, PlantTag.TRAP)),
    BONK_CHOY(List.of()),
    PHAT_BEET(List.of(PlantTag.AOE)),
    CHOMPER(List.of()),
    WASABI_WHIP(List.of(PlantTag.FIRE)),
    KIWIBEAST(List.of(PlantTag.AOE, PlantTag.WARM_UP)),
    WALL_NUT(List.of()),
    TALL_NUT(List.of()),
    ENDURIAN(List.of()),
    GARLIC(List.of()),
    SWEET_POTATO(List.of()),
    EXPLODE_O_NUT(List.of(PlantTag.EXPLOSIVE)),
    PUMPKIN(List.of(PlantTag.STACK, PlantTag.CAN_PLANT_ON_OTHERS, PlantTag.CAN_OTHERS_PLANT_ON_THIS)),
    SUN_BEAN(List.of(PlantTag.SUN)),
    TORCHWOOD(List.of(PlantTag.FIRE)),
    MAGNET_SHROOM(List.of(PlantTag.SHOORM, PlantTag.MAGIC)),
    HYPNO_SHROOM(List.of(PlantTag.SHOORM, PlantTag.MAGIC)),
    CAT_TAIL(List.of()),
    IMITATER(List.of(PlantTag.IMITATOR)),
    ICE_SHROOM(List.of(PlantTag.SHOORM, PlantTag.ICE)),
    LILY_PAD(List.of(PlantTag.WATER, PlantTag.LILY_PAD, PlantTag.CAN_OTHERS_PLANT_ON_THIS)),
    HOT_POTATO(List.of(PlantTag.FIRE)),
    GRAVE_BUSTER(List.of()),
    ENLIGHTEN_MINT(List.of()),
    APPEASE_MINT(List.of()),
    ARMA_MINT(List.of()),
    BOMBARD_MINT(List.of()),
    ENFORCE_MINT(List.of()),
    REINFORCE_MINT(List.of()),
    ENCHANT_MINT(List.of()),
    PIERCE_MINT(List.of()),
    CAT_TAIL_MINT(List.of());

    private final List<PlantTag> tags;

    PlantTagsMap(List<PlantTag> tags) {
        this.tags = tags;
    }

    public List<PlantTag> getTags() {
        return tags;
    }
}