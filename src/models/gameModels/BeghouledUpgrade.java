package models.gameModels;

import models.gameModels.enums.PlantType;

/**
 * یک قانون ارتقا در مینی‌گیم Beghouled (طبق بخش «انواع ارتقا» داک):
 * گیاه مبدا -> گیاه مقصد با هزینه خورشید مشخص.
 * طبق داک با پرداخت هزینه، «تمام» گیاهان هم‌نوع داخل زمین یکجا ارتقا می‌یابند.
 */
public class BeghouledUpgrade {

    private final PlantType from;
    private final PlantType to;
    private final int sunCost;

    public BeghouledUpgrade(PlantType from, PlantType to, int sunCost) {
        this.from = from;
        this.to = to;
        this.sunCost = sunCost;
    }

    public PlantType getFrom() {
        return from;
    }

    public PlantType getTo() {
        return to;
    }

    public int getSunCost() {
        return sunCost;
    }
}
