package com.workshop.models.gameModels.enums;

// Damage-based appearance level for destructible objects that stay on the board
// while taking hits (graves, barrels). The view picks a different sprite per state.
public enum IntegrityState {
    INTACT,
    DAMAGED,
    CRITICALLY_DAMAGED;
}
