package models.gameModels.enums;

import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.ZombieAbility;
import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.AttackStrategy;
import java.util.List;

/**
 * اطلاعات پایه هر نوع زامبی، مطابق فایل اکسل zombies.xlsx:
 * - firstHp: ستون Hitpoints
 * - eatDps: ستون EatDPS (دمیج خوردن گیاه در هر ثانیه)
 * - speedTilesPerSecond: ستون Speed (خانه بر ثانیه)
 * - waveCost: ستون Wave Cost (هزینه‌ای که این زامبی از بودجه موج مصرف می‌کند)
 */
public enum ZombieType {
    DEFAULT("Default", ZombieAbilityType.NONE, ZombieTagsMap.DEFAULT, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 100, List.of()),
    CONE_HEAD("cone head", ZombieAbilityType.NONE, ZombieTagsMap.CONE_HEAD, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 200, List.of(ArmorType.CONE)),
    BUCKET_HEAD("bucket head", ZombieAbilityType.NONE, ZombieTagsMap.BUCKET_HEAD, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 400, List.of(ArmorType.BUCKET)),
    BRICK_HEAD("brick head", ZombieAbilityType.NONE, ZombieTagsMap.BRICK_HEAD, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 700, List.of(ArmorType.BLOCK)),

    // شوالیه دو تا آرمور داره (هم کلاهخود و هم زره)
    KNIGHT("knight", ZombieAbilityType.NONE, ZombieTagsMap.KNIGHT, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 550, List.of(ArmorType.HELMET, ArmorType.CHAIN_MAIL)),

    GARGANTUAR("Gargantuar", ZombieAbilityType.THROW_IMP, ZombieTagsMap.GARGANTUAR, ZombieAttackStrategyType.KILL, 3600, 1500, 0.24, 1500, List.of()),
    IMP("Imp", ZombieAbilityType.NONE, ZombieTagsMap.IMP, ZombieAttackStrategyType.BITE, 190, 100, 0.22, 100, List.of()),

    RA("Ra", ZombieAbilityType.STEAL_SUN_FROM_BOARD, ZombieTagsMap.RA, ZombieAttackStrategyType.BITE, 190, 100, 0.2, 100, List.of()),
    EXPLORER("Explorer", ZombieAbilityType.NONE, ZombieTagsMap.EXPLORER, ZombieAttackStrategyType.BITE, 250, 100, 0.25, 250, List.of()),
    TOMB_RAISER("Tomb raiser", ZombieAbilityType.BUILD_GRAVE, ZombieTagsMap.TOMB_RAISER, ZombieAttackStrategyType.BITE, 380, 100, 0.185, 300, List.of()),

    DODO("Dodo", ZombieAbilityType.NONE, ZombieTagsMap.DODO, ZombieAttackStrategyType.BITE, 490, 100, 0.3, 600, List.of()),
    HUNTER("Hunter", ZombieAbilityType.THROW_PROJECTILE, ZombieTagsMap.HUNTER, ZombieAttackStrategyType.BITE, 700, 100, 0.12, 500, List.of()),
    TROGLOBITE("Troglobite", ZombieAbilityType.NONE, ZombieTagsMap.TROGLOBITE, ZombieAttackStrategyType.BITE, 470, 100, 0.185, 600, List.of(ArmorType.ICE_BLOCK)),

    FISHERMAN("Fisherman", ZombieAbilityType.FISH_PLANT, ZombieTagsMap.FISHERMAN, ZombieAttackStrategyType.BITE, 1000, 100, 0.185, 700, List.of()),
    OCTOPUS("Octopus", ZombieAbilityType.THROW_PROJECTILE, ZombieTagsMap.OCTOPUS, ZombieAttackStrategyType.BITE, 910, 100, 0.12, 900, List.of()),
    SNORKEL("Snorkel", ZombieAbilityType.NONE, ZombieTagsMap.SNORKEL, ZombieAttackStrategyType.BITE, 350, 100, 0.185, 200, List.of()),

    JUGGLER("Juggler", ZombieAbilityType.DEFENCE_SPIN, ZombieTagsMap.JUGGLER, ZombieAttackStrategyType.BITE, 420, 100, 0.2, 450, List.of()),
    WIZARD("Wizard", ZombieAbilityType.CAT_CURSE, ZombieTagsMap.WIZARD, ZombieAttackStrategyType.BITE, 490, 100, 0.12, 800, List.of()),
    KING("King", ZombieAbilityType.KNIGHT_ZOMBIES, ZombieTagsMap.KING, ZombieAttackStrategyType.BITE, 1000, 100, 0, 750, List.of()),
    IMP_DRAGON("Imp Dragon", ZombieAbilityType.NONE, ZombieTagsMap.IMP_DRAGON, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 150, List.of()),

    ALLSTAR("Allstar", ZombieAbilityType.NONE, ZombieTagsMap.ALLSTAR, ZombieAttackStrategyType.KILL, 1100, 100, 0.16, 1000, List.of()),
    ARCADE("Arcade", ZombieAbilityType.NONE, ZombieTagsMap.ARCADE, ZombieAttackStrategyType.BITE, 490, 100, 0.19, 600, List.of(ArmorType.ARCADE_MACHINE)),
    PARASOL("Umbrella", ZombieAbilityType.NONE, ZombieTagsMap.UMBRELLA, ZombieAttackStrategyType.BITE, 350, 100, 0.25, 200, List.of()),
    TURQUOISE("Turquoise", ZombieAbilityType.STEAL_SUN_FROM_PLAYER, ZombieTagsMap.TURQUOISE, ZombieAttackStrategyType.BITE, 250, 100, 0.185, 500, List.of()),
    PROSPECTOR("Prospector", ZombieAbilityType.NONE, ZombieTagsMap.PROSPECTOR, ZombieAttackStrategyType.BITE, 190, 100, 0.16, 200, List.of()),
    PIANO("Piano", ZombieAbilityType.PLAY_PIANO, ZombieTagsMap.PIANO, ZombieAttackStrategyType.BITE, 840, 4000, 0.12, 450, List.of()),
    NEWS_PAPER("News Paper", ZombieAbilityType.NONE, ZombieTagsMap.NEWS_PAPER, ZombieAttackStrategyType.BITE, 460, 200, 0.22, 700, List.of(ArmorType.NEWSPAPER)),
    BARREL_ROLLER("Barrel Roller", ZombieAbilityType.BARREL_ROLL, ZombieTagsMap.BARREL_ROLLER, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 500, List.of(ArmorType.BARREL)),
    PEASHOOTER_ZOMBIE("Peashooter Zombie", ZombieAbilityType.PEASHOOTER_ZOMBIE_ABILITY, ZombieTagsMap.DEFAULT, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 150, List.of()),
    WALLNUT_ZOMBIE("Wallnut Zombie", ZombieAbilityType.NONE, ZombieTagsMap.DEFAULT, ZombieAttackStrategyType.BITE, 4000, 100, 0.1, 250, List.of()), // سرعت کم، جان زیاد
    JALAPENO_ZOMBIE("Jalapeno Zombie", ZombieAbilityType.JALAPENO_ZOMBIE_ABILITY, ZombieTagsMap.DEFAULT, ZombieAttackStrategyType.BITE, 190, 100, 0.185, 200, List.of()),
    SQUASH_ZOMBIE("Squash Zombie", ZombieAbilityType.SQUASH_ZOMBIE_ABILITY, ZombieTagsMap.DEFAULT, ZombieAttackStrategyType.BITE, 190, 100, 0.4, 250, List.of()); // سرعت بالا

    private final String zombieName;
    private final ZombieAbilityType abilityType;
    private final ZombieTagsMap tagsMap;
    private final ZombieAttackStrategyType attackStrategyType;
    private final int firstHp;
    private final int eatDps;                    // ستون EatDPS اکسل
    private final double speedTilesPerSecond;    // ستون Speed اکسل
    private final int waveCost;                  // ستون Wave Cost اکسل
    private final List<ArmorType> defaultArmors;

    ZombieType(String zombieName, ZombieAbilityType abilityType, ZombieTagsMap tagsMap, ZombieAttackStrategyType attackStrategyType,
               int firstHp, int eatDps, double speedTilesPerSecond, int waveCost, List<ArmorType> defaultArmors) {
        this.zombieName = zombieName;
        this.abilityType = abilityType;
        this.tagsMap = tagsMap;
        this.attackStrategyType = attackStrategyType;
        this.firstHp = firstHp;
        this.eatDps = eatDps;
        this.speedTilesPerSecond = speedTilesPerSecond;
        this.waveCost = waveCost;
        this.defaultArmors = defaultArmors;
    }

    public String getZombieName() {
        return zombieName;
    }

    public int getFirstHp() {
        return firstHp;
    }

    public int getEatDps() {
        return eatDps;
    }

    public double getSpeedTilesPerSecond() {
        return speedTilesPerSecond;
    }

    public int getWaveCost() {
        return waveCost;
    }

    /**
     * سرعت حرکت بر حسب پیکسل در هر تیک.
     * هر خانه = ۱۰۰ پیکسل و هر ثانیه = ۱۰ تیک، پس: speed * 100 / 10
     */
    public float getSpeedPerTick() {
        return (float) (speedTilesPerSecond * 100.0 / 10.0);
    }

    public ZombieAbility createAbility(Zombie zombie) {
        return abilityType.createAbility(zombie);
    }

    public List<ZombieTagType> getTags() {
        return tagsMap.getTags();
    }

    public AttackStrategy createAttackStrategy() {
        return attackStrategyType.createStrategy(eatDps);
    }

    // 🌟 این متد آرمورهای پیش‌فرض را برای قرار دادن روی زامبی برمی‌گرداند
    public List<ArmorType> getDefaultArmors() {
        return defaultArmors;
    }

    public static ZombieType fromString(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        for (ZombieType type : ZombieType.values()) {
            if (type.zombieName.equalsIgnoreCase(name.trim())) {
                return type;
            }
        }
        return null;
    }
}
