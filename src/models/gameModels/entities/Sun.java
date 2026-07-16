package models.gameModels.entities;

import ObjectDTO.SunDTO;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.SunType;

/**
 * خورشید.
 * 🌟 چرخه حیات خودکار: با ساخته شدن، خودش را در CurrentGameData ثبت می‌کند
 * و با collect() یا expire() خودش را از همه لیست‌ها حذف می‌کند.
 */
public class Sun extends Entity implements Moveable, GridObject {
    /** مدت سقوط خورشید آسمانی تا رسیدن به زمین (تیک) */
    private static final int MIDDLE_ROW_FALL_TICKS = 50; // kept only for backward reference; falling now uses FALL_DURATION_TICKS
    /** doc: a falling sky sun takes 5 seconds (50 ticks) to reach the ground, on every row */
    private static final int FALL_DURATION_TICKS = 50;
    /** مدت ماندن خورشید آسمانی روی زمین قبل از نابودی (تیک) */
    private static final int GROUND_LIFETIME_TICKS = 10;

    private float ComingFromSkySpeed = 100.0f;
    private float speed;
    private Tile tile;
    private float remainingLifeTime = 5.0f;

    private SunType sunType = SunType.NORMAL;
    private boolean isOnGround;
    private int sunCount;
    private int value = 25;
    private boolean collected = false;

    /** شمارنده تیک‌های باقی‌مانده تا فرود */
    /** شمارنده تیک‌های باقی‌مانده روی زمین */
    private int groundTicksRemaining = GROUND_LIFETIME_TICKS;
    /** ticks elapsed since the sky sun started falling */
    private int fallTicksElapsed = 0;
    /**
     * فقط خورشیدهای آسمانی بعد از فرود عمر محدود دارند؛
     * خورشید تولیدی گیاهان طبق داک نامتناهی روی گیاه می‌ماند.
     */
    private boolean expiresOnGround = false;

    public Sun(Tile tile, float remainingLifeTime, SunType sunType, boolean isOnGround) {
        super();
        this.tile = tile;
        this.remainingLifeTime = remainingLifeTime;
        this.sunType = sunType != null ? sunType : SunType.NORMAL;
        this.isOnGround = isOnGround;
        this.value = this.sunType.getSunCountOnGround();
        if (isOnGround) speed = ComingFromSkySpeed;
        else speed = 0;
        initPosition();
        registerSelf();
    }

    /** سازگار با SpawnService: new Sun(value, isRadioactive, targetTile) */
    public Sun(int value, boolean isRadioactive, Tile tile) {
        super();
        this.tile = tile;
        setValue(value);
        setRadioactive(isRadioactive);
        this.isOnGround = false;
        initPosition();
        registerSelf();
    }

    /** سازگار با NormalGame: new Sun() و بعد ست کردن با setter ها */
    public Sun() {
        super();
        registerSelf();
    }

    private void initPosition() {
        if (tile != null) {
            // مبدا بالا-چپ: خورشیدِ در حال سقوط از y=0 شروع می‌کند و y زیاد می‌شود
            this.position = new Vec2(tile.getCol() * 100, isOnGround ? tile.getRow() * 100 : 0);
        } else {
            this.position = new Vec2(0, 0);
        }
    }

    /** 🌟 ثبت خودکار: هر خورشیدی که ساخته شود خودش وارد لیست‌های بازی می‌شود */
    private void registerSelf() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.registerEntity(this);
        }
        // As soon as a sun spawns (falling OR landed), it is added to its target tile's sun list
        if (tile != null && !tile.getSuns().contains(this)) {
            tile.addSun(this);
        }
    }

    @Override
    public String update() {
        if (collected) return "";
        if (position == null) initPosition();
        if (tile == null || position == null) return "";

        if (!isOnGround) {
            // 🌟 خورشید آسمانی: سقوط با شمارنده تیک — حدودا FALL_DURATION_TICKS تیک تا زمین طول می‌کشد
            expiresOnGround = true;

            // سقوط به سمت زمین (مبدا بالا-چپ: y زیاد می‌شود) — درون‌یابی خطی بر اساس تیک‌های سپری‌شده
            float targetY = tile.getRow() * 100f;
            fallTicksElapsed++;
            // linear interpolation so the sun reaches the ground exactly after 5 seconds (doc)
            position.y = targetY * Math.min(1f, fallTicksElapsed / (float) FALL_DURATION_TICKS);

            if (fallTicksElapsed >= FALL_DURATION_TICKS) {
                position.y = targetY;
                speed = 0;
                isOnGround = true;
                groundTicksRemaining = GROUND_LIFETIME_TICKS;
                if (sunType == SunType.RADIO_ACTIVE) {
                    // doc: a radioactive sun that reaches the ground turns into a NORMAL sun
                    sunType = SunType.NORMAL;
                    value = 25;
                }
                sunCount = sunType.getSunCountOnGround();
                return GameMechanismMessages.SUN_REACHED_GROUND.getFormatted(tile.getCol(), tile.getRow());
            }
            sunCount = sunType.getSunCountOnAir();
        } else if (expiresOnGround) {
            // 🌟 بعد از فرود، خورشید فقط GROUND_LIFETIME_TICKS تیک روی زمین می‌ماند و بعد نابود می‌شود
            groundTicksRemaining--;
            if (groundTicksRemaining <= 0) {
                expire();
            }
        }
        return "";
    }

    /**
     * جمع شدن خورشید توسط بازیکن:
     * مقدارش به sunAmount اضافه و خودش به صورت خودکار از همه لیست‌ها حذف می‌شود.
     */
    public String collect() {
        if (collected) return "";
        // doc: a radioactive sun collected WHILE FALLING explodes instead of giving sun
        if (sunType == SunType.RADIO_ACTIVE && !isOnGround) {
            collected = true;
            String explosion = explodeRadioactive();
            removeFromGame();
            return explosion;
        }
        collected = true;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        String questMessages = "";
        if (gameData != null) {
            gameData.increaseSun(getValue());
            // پیشرفت کوئست «آفتاب گیر روزانه»
            questMessages = services.QuestService.onSunCollected(getValue());
        }
        removeFromGame(); // حذف از sunsOnFloor و currentLivingThings و تایل
        return questMessages;
    }

    /** پایان عمر خورشید بدون جمع شدن */
    public void expire() {
        if (collected) return;
        collected = true;
        removeFromGame();
    }

    /** doc: 150 dmg to zombies in a 5x5 square and 80 dmg to plants in a 3x3 square around the target tile */
    private String explodeRadioactive() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || tile == null) return "";
        int centerRow = tile.getRow();
        int centerCol = tile.getCol();
        for (models.gameModels.entities.zombies.Zombie zombie
                : new java.util.ArrayList<>(gameData.getZombies())) {
            if (Math.abs(zombie.getRow() - centerRow) <= 2 && Math.abs(zombie.getColumn() - centerCol) <= 2) {
                zombie.takeDamage(150);
            }
        }
        for (models.gameModels.entities.plants.Plant plant
                : new java.util.ArrayList<>(gameData.getPlants())) {
            if (Math.abs(plant.getRow() - centerRow) <= 1 && Math.abs(plant.getColumn() - centerCol) <= 1) {
                plant.takeDamage(80);
            }
        }
        return "The radioactive sun exploded! Zombies in the 5x5 area took 150 damage and plants in the 3x3 area took 80 damage.";
    }

    @Override
    public void changePosition(Vec2 distance) {
    }

    @Override
    public Tile getTile() {
        return tile; // قبلا اشتباها null برمی‌گرداند
    }

    public void setTile(Tile tile) {
        if (this.tile != null) this.tile.removeSun(this);
        this.tile = tile;
        if (tile != null && !tile.getSuns().contains(this)) {
            tile.addSun(this);
        }
        initPosition();
    }

    public double getRemainingLifeTime() {
        return remainingLifeTime;
    }

    public SunType getSunType() {
        return sunType;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
        if (sunType != SunType.RADIO_ACTIVE) {
            sunType = (value >= 100) ? SunType.SPECIAL : SunType.NORMAL;
        }
    }

    public void setRadioactive(boolean radioactive) {
        if (radioactive) {
            sunType = SunType.RADIO_ACTIVE;
        } else if (sunType == SunType.RADIO_ACTIVE) {
            sunType = SunType.NORMAL;
        }
    }

    public boolean isOnGround() {
        return isOnGround;
    }

    public int getSunCount() {
        return sunCount;
    }

    /**
     * تبدیل وضعیت فعلی خورشید به یک DTO سبک جهت ذخیره در JSON.
     */
    public SunDTO toDTO() {
        SunDTO dto = new SunDTO();

        dto.row = (this.tile != null) ? this.tile.getRow() : -1;
        dto.col = (this.tile != null) ? this.tile.getCol() : -1;

        if (this.position != null) {
            dto.x = this.position.x;
            dto.y = this.position.y;
        }

        dto.speed = this.speed;
        dto.isOnGround = this.isOnGround;
        dto.sunType = this.sunType;
        dto.value = this.value;
        dto.remainingLifeTime = this.remainingLifeTime;

        return dto;
    }

    /**
     * بازگردانی ویژگی‌های فیزیکی خورشید از روی اطلاعات DTO.
     */
    public void restoreFromDTO(SunDTO dto) {
        this.speed = dto.speed;
        this.isOnGround = dto.isOnGround;
        this.sunType = dto.sunType;
        this.value = dto.value;
        this.remainingLifeTime = dto.remainingLifeTime;

        // بازنویسی دقیق مختصات پیکسلی زمان سیو
        if (this.position != null) {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }
    }
}
