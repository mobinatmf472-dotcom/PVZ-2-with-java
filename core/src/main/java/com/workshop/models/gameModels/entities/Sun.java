package com.workshop.models.gameModels.entities;

import com.workshop.ObjectDTO.SunDTO;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.SunType;
import com.badlogic.gdx.math.Vector2;

public class Sun extends Entity implements Moveable, GridObject {
    // Falling from the sky takes 5 seconds (was 50 ticks); afterwards the sun
    // lives on the ground for `remainingLifeTime` seconds (default 5s).
    private static final float FALL_DURATION_SECONDS = 5.0f;

    private float comingFromSkySpeed = 100.0f;
    private float speed;
    private Tile tile;
    private float remainingLifeTime = 5.0f;

    private SunType sunType = SunType.NORMAL;
    private boolean isOnGround;
    private int value = 25;
    private boolean collected = false;

    private float fallSecondsElapsed = 0f;
    private boolean expiresOnGround = false;

    // وقتی Ra زامبی در حالِ دزدیدنِ این خورشید است، خورشید باید دقیقاً مسیرِ طبیعیِ خودش
    // (افتادن از آسمان و نشستن روی زمین) را طی کند و بدونِ هیچ جابه‌جاییِ اضافه‌ای سرِ جایش
    // بماند؛ فقط شمارشِ انقضا/عمرِ روی‌زمین متوقف می‌شود تا خورشید زودتر از پایانِ کاملِ اکشنِ
    // دزدی (که خودِ StealSunFromBoard مسئولِ حذفِ نهاییِ آن است) به‌طورِ طبیعی منقضی نشود
    private boolean beingStolen = false;

    // مدتِ زمانی که از ساخته‌شدنِ این خورشید می‌گذرد (چه هنوز در حالِ افتادن باشد چه روی زمین)؛
    // برای این نگه داشته می‌شود که مثلاً Ra زامبی فقط بعد از گذشتِ مدتی (نه بلافاصله) بتواند
    // این خورشید را هدف بگیرد و بازیکن یک فرصتِ کوتاه برای جمع‌کردنش داشته باشد
    private float ageSeconds = 0f;

    public Sun(Tile tile, float remainingLifeTime, SunType sunType, boolean isOnGround) {
        super();
        this.tile = tile;
        this.remainingLifeTime = remainingLifeTime;
        this.sunType = sunType != null ? sunType : SunType.NORMAL;
        this.isOnGround = isOnGround;
        this.value = this.sunType.getSunCountOnGround();
        if (isOnGround) speed = comingFromSkySpeed;
        else speed = 0;
        initPosition();
        registerSelf();
    }

    public Sun(int value, boolean isRadioactive, Tile tile) {
        super();
        this.tile = tile;
        setValue(value);
        setRadioactive(isRadioactive);
        this.isOnGround = false;
        initPosition();
        registerSelf();
    }

    public Sun() {
        super();
        registerSelf();
    }

    private void initPosition() {
        if (tile != null) {
            this.position = new Vector2(tile.getCol() * 100, isOnGround ? tile.getRow() * 100 : 0);
        } else {
            this.position = new Vector2(0, 0);
        }
    }

    private void registerSelf() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null) {
            gameData.registerEntity(this);
        }
        if (tile != null && !tile.getSuns().contains(this)) {
            tile.addSun(this);
        }
    }

    @Override
    // هر فریم (بر اساس delta) افتادن و طول عمر خورشید را به‌روز می‌کند
    public void update(float delta) {
        ageSeconds += delta;
        if (collected) return;
        if (position == null) initPosition();
        if (tile == null || position == null) return;

        if (!isOnGround) {
            expiresOnGround = true;

            float targetY = tile.getRow() * 100f;
            fallSecondsElapsed += delta;
            position.y = targetY * Math.min(1f, fallSecondsElapsed / FALL_DURATION_SECONDS);

            if (fallSecondsElapsed >= FALL_DURATION_SECONDS) {
                position.y = targetY;
                speed = 0;
                isOnGround = true;
                if (sunType == SunType.RADIO_ACTIVE) {
                    sunType = SunType.NORMAL;
                    value = 25;
                }
            }
        } else if (expiresOnGround && !beingStolen) {
            // وقتی در حالِ دزدیده‌شدن است، شمارشِ انقضای طبیعی متوقف می‌شود تا خورشید زودتر از
            // پایانِ کاملِ اکشنِ دزدی از بین نرود؛ حذفِ نهایی را خودِ StealSunFromBoard انجام می‌دهد
            remainingLifeTime -= delta;
            if (remainingLifeTime <= 0f) {
                expire();
            }
        }
    }

    public String collect() {
        if (collected) return "";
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
            questMessages = com.workshop.services.QuestService.onSunCollected(getValue());
        }
        removeFromGame();
        return questMessages;
    }

    public void expire() {
        if (collected) return;
        collected = true;
        removeFromGame();
    }

    private String explodeRadioactive() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null || tile == null) return "";
        int centerRow = tile.getRow();
        int centerCol = tile.getCol();
        for (Zombie zombie
                : new java.util.ArrayList<>(gameData.getZombies())) {
            if (Math.abs(zombie.getRow() - centerRow) <= 2 && Math.abs(zombie.getColumn() - centerCol) <= 2) {
                zombie.takeDamage(150);
            }
        }
        for (Plant plant
                : new java.util.ArrayList<>(gameData.getPlants())) {
            if (Math.abs(plant.getRow() - centerRow) <= 1 && Math.abs(plant.getColumn() - centerCol) <= 1) {
                plant.takeDamage(80);
            }
        }
        return "The radioactive sun exploded! Zombies in the 5x5 area took 150 damage and plants in the 3x3 area took" +
                " 80 damage.";
    }

    @Override
    public void changePosition(Vector2 distance) {
    }

    @Override
    public Tile getTile() {
        return tile;
    }

    public void setTile(Tile tile) {
        if (this.tile != null) this.tile.removeSun(this);
        this.tile = tile;
        if (tile != null && !tile.getSuns().contains(this)) {
            tile.addSun(this);
        }
        initPosition();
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

    public float getAgeSeconds() {
        return ageSeconds;
    }

    public boolean isBeingStolen() {
        return beingStolen;
    }

    public void setBeingStolen(boolean beingStolen) {
        this.beingStolen = beingStolen;
    }

    // ظاهر خورشید بر اساس این استیت انتخاب می‌شود (افتادن از آسمان / روی زمین / جمع‌شده)
    public com.workshop.models.gameModels.enums.SunState getSunState() {
        if (collected) return com.workshop.models.gameModels.enums.SunState.COLLECTED;
        return isOnGround ? com.workshop.models.gameModels.enums.SunState.ON_GROUND
                : com.workshop.models.gameModels.enums.SunState.FALLING;
    }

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

    public void restoreFromDTO(SunDTO dto) {
        this.speed = dto.speed;
        this.isOnGround = dto.isOnGround;
        this.sunType = dto.sunType;
        this.value = dto.value;
        this.remainingLifeTime = dto.remainingLifeTime;

        if (this.position != null) {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }
    }
}
