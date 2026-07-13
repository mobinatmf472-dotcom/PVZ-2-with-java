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
    private static final float FALL_SPEED_PER_TICK = 10f;

    private float ComingFromSkySpeed = 100.0f;
    private float speed;
    private Tile tile;
    private float remainingLifeTime = 5.0f;

    private SunType sunType = SunType.NORMAL;
    private boolean isOnGround;
    private int sunCount;
    private int value = 25;
    private boolean collected = false;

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
    }

    @Override
    public String update() {
        if (collected) return "";
        if (position == null) initPosition();
        if (tile == null || position == null) return "";

        if (!isOnGround) {
            // سقوط به سمت زمین (مبدا بالا-چپ: y زیاد می‌شود)
            position.y = Math.min(position.y + FALL_SPEED_PER_TICK, tile.getRow() * 100);

            if (getRow() == tile.getRow()) {
                speed = 0;
                isOnGround = true;
                sunCount = sunType.getSunCountOnGround();
                return GameMechanismMessages.SUN_REACHED_GROUND.getFormatted(tile.getCol(), tile.getRow());
            }
            sunCount = sunType.getSunCountOnAir();
        }
        return "";
    }

    /**
     * جمع شدن خورشید توسط بازیکن:
     * مقدارش به sunAmount اضافه و خودش به صورت خودکار از همه لیست‌ها حذف می‌شود.
     */
    public String collect() {
        if (collected) return "";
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

    @Override
    public void changePosition(Vec2 distance) {
    }

    @Override
    public Tile getTile() {
        return tile; // قبلا اشتباها null برمی‌گرداند
    }

    public void setTile(Tile tile) {
        this.tile = tile;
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
