package models.enums;

/**
 * رویدادهای بازی که روی پیشرفت کوئست‌ها اثر دارند.
 * payload هر رویداد: SUN_COLLECTED -> Integer، ZOMBIE_KILLED -> Zombie، LEVEL_WON -> Game، بقیه -> null
 */
public enum QuestEvent {
    SUN_COLLECTED,
    ZOMBIE_KILLED,
    LAWN_MOWER_KILL,
    LEVEL_WON,
    LEVEL_LOST
}
