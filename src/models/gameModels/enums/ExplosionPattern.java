package models.gameModels.enums;

public enum ExplosionPattern {
    SINGLE_TILE,    // مثل Squash و Potato Mine
    AREA_3X3,       // مثل Cherry Bomb
    ROW,            // مثل Jalapeno
    WHOLE_BOARD,
    DYNAMIC_ADJACENT
}