package models.gameModels.enums;

public enum SunType {
    NORMAL(25,25),
    SPECIAL(50,50),
    RADIO_ACTIVE(150,25);

    private final int sunCountOnAir;
    private final int sunCountOnGround;

    SunType(int sunCountOnAir, int sunCountOnGround ) {
        this.sunCountOnAir = sunCountOnAir;
        this.sunCountOnGround=sunCountOnGround;
    }

    public int getSunCountOnAir() {
        return sunCountOnAir;
    }

    public int getSunCountOnGround() {
        return sunCountOnGround;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
