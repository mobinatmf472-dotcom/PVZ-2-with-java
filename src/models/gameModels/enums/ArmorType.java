package models.gameModels.enums;

public enum ArmorType {
    CONE(370, false),               // مخروط (غیر فلزی)
    BUCKET(1100, true),             // سطل (فلزی)
    BLOCK(2200, false),             // آجر / بلوک (غیر فلزی)
    CHAIN_MAIL(1600, true),         // زره شانه‌ای / زره شوالیه (فلزی)
    HELMET(1600, true),             // تاج یا کلاهخود شوالیه (فلزی)
    NEWSPAPER(800, false),
    BARREL(700, false),           // wooden barrel of the Barrel Roller Zombie (non-metallic)
    ARCADE_MACHINE(1290, false),  // doc: the arcade machine has as much health as a bucket-head zombie (190+1100)
    ICE_BLOCK(700, false);        // ice block pushed by the Troglobite

    private final int hp;
    private final boolean isMetallic;

    ArmorType(int hp, boolean isMetallic) {
        this.hp = hp;
        this.isMetallic = isMetallic;
    }

    public int getHp() {
        return hp;
    }

    public boolean isMetallic() {
        return isMetallic;
    }
}