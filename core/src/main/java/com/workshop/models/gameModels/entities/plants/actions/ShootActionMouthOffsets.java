package com.workshop.models.gameModels.entities.plants.actions;

import com.workshop.models.gameModels.entities.projectile.PlantProjectile;
import com.workshop.models.gameModels.enums.PlantType;
import com.badlogic.gdx.math.Vector2;

import java.util.HashMap;
import java.util.Map;

final class ShootActionMouthOffsets {

    private static final Map<PlantType, Vector2> DEFAULT_CASE_MOUTH_OFFSETS = new HashMap<>();
    static {
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEASHOOTER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.REPEATER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.THREEPEATER, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SNOW_PEA, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.ROTOBAGA, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEA_POD, new Vector2(22.0f, -26.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SPLIT_PEA, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CITRON, new Vector2(0f, 0f));// خودش 0 و 0 عه
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CAULIPOWER, new Vector2(-22.0f, 115.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.ELECTRIC_BLUEBERRY, new Vector2(20.0f, 35.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.BOWLING_BULB, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CACTUS, new Vector2(44.0f, 42.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.FIRE_PEASHOOTER, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.STARFRUIT, new Vector2(0f, 0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.GOO_PEASHOOTER, new Vector2(76.0f, 23.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MEGA_GATLING_PEA, new Vector2(50.0f, 19.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.SEA_SHROOM, new Vector2(39.0f, 14.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PUFF_SHROOM, new Vector2(26.0f, -6.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.FUME_SHROOM, new Vector2(73.0f, 37.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CABBAGE_PULT, new Vector2(75.0f, 107.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.KERNEL_PULT, new Vector2(53.0f, 143.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MELON_PULT, new Vector2(54.0f, 93.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.WINTER_MELON, new Vector2(54.0f, 93.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.PEPPER_PULT, new Vector2(69.0f, 92.0f));
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.MAGNET_SHROOM, new Vector2(0f, 0f));//چرا این شکلیه
        DEFAULT_CASE_MOUTH_OFFSETS.put(PlantType.CAT_TAIL, new Vector2(0f, 0f));// انیمیشن گیاهش نیست
    }

    private ShootActionMouthOffsets() {
    }

    static Vector2 getMouthOffsetForPlant(PlantType plantType) {
        return DEFAULT_CASE_MOUTH_OFFSETS.getOrDefault(plantType, PlantProjectile.DEFAULT_MOUTH_OFFSET);
    }
}
