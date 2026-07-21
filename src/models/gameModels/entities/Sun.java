package models.gameModels.entities;

import ObjectDTO.SunDTO;
import models.enums.messages.GameMechanismMessages;
import models.gameModels.CurrentGameData;
import models.gameModels.Vec2;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.enums.SunType;

public class Sun extends Entity implements Moveable, GridObject {
    private static final int MIDDLE_ROW_FALL_TICKS = 50;
    private static final int FALL_DURATION_TICKS = 50;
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

    private int groundTicksRemaining = GROUND_LIFETIME_TICKS;
    private int fallTicksElapsed = 0;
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
            this.position = new Vec2(tile.getCol() * 100, isOnGround ? tile.getRow() * 100 : 0);
        } else {
            this.position = new Vec2(0, 0);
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
    // هر تیک افتادن و طول عمر خورشید را به‌روز می‌کند
    public String update() {
        if (collected) return "";
        if (position == null) initPosition();
        if (tile == null || position == null) return "";

        if (!isOnGround) {
            expiresOnGround = true;

            float targetY = tile.getRow() * 100f;
            fallTicksElapsed++;
            position.y = targetY * Math.min(1f, fallTicksElapsed / (float) FALL_DURATION_TICKS);

            if (fallTicksElapsed >= FALL_DURATION_TICKS) {
                position.y = targetY;
                speed = 0;
                isOnGround = true;
                groundTicksRemaining = GROUND_LIFETIME_TICKS;
                if (sunType == SunType.RADIO_ACTIVE) {
                    sunType = SunType.NORMAL;
                    value = 25;
                }
                sunCount = sunType.getSunCountOnGround();
                return GameMechanismMessages.SUN_REACHED_GROUND.getFormatted(tile.getCol(), tile.getRow());
            }
            sunCount = sunType.getSunCountOnAir();
        } else if (expiresOnGround) {
            groundTicksRemaining--;
            if (groundTicksRemaining <= 0) {
                expire();
            }
        }
        return "";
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
            questMessages = services.QuestService.onSunCollected(getValue());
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
