package com.workshop.models.gameModels.enums;

import java.util.List;

public enum ZombieTagsMap {
    DEFAULT(List.of()),
    CONE_HEAD(List.of()),
    BUCKET_HEAD(List.of()),
    BRICK_HEAD(List.of()),
    KNIGHT(List.of()),
    GARGANTUAR(List.of()),
    IMP(List.of()),
    RA(List.of()),
    EXPLORER(List.of(ZombieTagType.HAD_BURNER)),
    TOMB_RAISER(List.of()),
    DODO(List.of(ZombieTagType.CAN_FLY)),
    HUNTER(List.of()),
    TROGLOBITE(List.of(ZombieTagType.ICE_OR_ARCADE_PUSHER)),
    FISHERMAN(List.of()),
    OCTOPUS(List.of()),
    SNORKEL(List.of(ZombieTagType.CAN_GO_UNDER_WATER)),
    JUGGLER(List.of(ZombieTagType.IS_JOGGLER)),
    WIZARD(List.of()),
    KING(List.of()),
    IMP_DRAGON(List.of(ZombieTagType.FIRE_IMMUNE)),
    ALLSTAR(List.of()),
    ARCADE(List.of(ZombieTagType.ICE_OR_ARCADE_PUSHER)),
    UMBRELLA(List.of()),
    TURQUOISE(List.of()),
    PROSPECTOR(List.of(ZombieTagType.CAN_SPAWN_FROM_GROUND)),
    PIANO(List.of()),
    NEWS_PAPER(List.of()),
    BARREL_ROLLER(List.of());

    private final List<ZombieTagType> tags;

    ZombieTagsMap(List<ZombieTagType> tags) {
        this.tags = tags;
    }

    public List<ZombieTagType> getTags() {
        return tags;
    }
}
