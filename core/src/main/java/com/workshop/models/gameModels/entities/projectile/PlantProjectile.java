package com.workshop.models.gameModels.entities.projectile;

import com.workshop.ObjectDTO.ProjectileDTO;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.enums.PlantProjectileType;

import java.util.HashSet;
import java.util.Set;
import com.badlogic.gdx.math.Vector2;

public class PlantProjectile extends Projectile {

    // مقدار پیش‌فرض آفست دهن: هر جا که به‌طور جداگانه یک Vector2 دیگر برای یک پرتاب خاص
    // مشخص نشود (مثلاً هنوز آن را سفارشی نکرده‌اید)، همین مقدار استفاده می‌شود
    public static final Vector2 DEFAULT_MOUTH_OFFSET = new Vector2(0f, 0f);

    private PlantProjectileType type;

    private int pierceRemaining = 0;
    private int splashDamage = 0;
    private float effectDurationSeconds = 0;
    private final Set<Object> hitTargets = new HashSet<>();

    // mouthOffset: فاصلهٔ دهن گیاه از وسط گیاه (بر حسب x و y)؛ این بردار روی خود گیاه ذخیره نمی‌شود
    // و صرفاً همین‌جا، دقیقاً لحظهٔ ساختن پروچکتایل، ساخته می‌شود؛ به همین دلیل هر پرتاب (حتی چند پرتاب هم‌زمان از یک گیاه) می‌تواند مقدار متفاوتی داشته باشد.
    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vector2 customSpeed,
            Vector2 mouthOffset) {
        super(startTile.getRow(),
                // قرارداد مرکز تایل (+50) هم‌راستا با گیاه و زامبی: تیر از مرکز تایلی گیاه
                // خارج می‌شود، نه از گوشهٔ پایین-چپ آن؛ اگر mouthOffset داده شده باشد، روی همین مرکز اعمال می‌شود
                new Vector2(startTile.getCol() * TILE_SIZE + TILE_SIZE / 2f + (mouthOffset != null ? mouthOffset.x : 0f),
                        startTile.getRow() * TILE_SIZE + TILE_SIZE / 2f + (mouthOffset != null ? mouthOffset.y : 0f)),
                damage,
                type.isLobbed());
        this.type = type;
        if (customSpeed != null) {
            setSpeed(customSpeed);
        } else {
            setSpeed(type.isLobbed() ? new Vector2(40f, 0f) : new Vector2(50f, 0f));
        }
    }

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage, Vector2 customSpeed) {
        this(startTile, type, damage, customSpeed, null);
    }

    public PlantProjectile(Tile startTile, PlantProjectileType type, int damage) {
        this(startTile, type, damage, null, null);
    }

    @Override
    public void update(float delta) {
        updatePhysics(delta);
    }

    public PlantProjectileType getType() {
        return type;
    }

    public void setType(PlantProjectileType type) {
        this.type = type;
    }

    public void setPierceRemaining(int pierceRemaining) {
        this.pierceRemaining = pierceRemaining;
    }

    public boolean consumePierce() {
        if (pierceRemaining > 0) {
            pierceRemaining--;
            return true;
        }
        return false;
    }

    public void setSplashDamage(int splashDamage) {
        this.splashDamage = splashDamage;
    }

    public int getSplashDamage() {
        return splashDamage;
    }

    public void setEffectDurationSeconds(float effectDurationSeconds) {
        this.effectDurationSeconds = effectDurationSeconds;
    }

    public float getEffectDurationSeconds() {
        return effectDurationSeconds;
    }

    public boolean hasAlreadyHit(Object target) {
        return hitTargets.contains(target);
    }

    public void markHit(Object target) {
        hitTargets.add(target);
    }

    // وضعیت گلوله‌ی گیاه را برای ذخیره‌سازی به DTO تبدیل می‌کند
    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = true;

        dto.row = this.row;
        dto.x = this.position.x;
        dto.y = this.position.y;
        dto.z = this.z;
        dto.speedZ = this.speedZ;
        dto.speedX = this.speed.x;
        dto.speedY = this.speed.y;
        dto.damage = this.damage;
        dto.lobbed = this.lobbed;
        dto.startX = this.startX;
        dto.maxTravelTiles = this.maxTravelTiles;

        dto.plantProjectileType = this.type;
        dto.pierceRemaining = this.pierceRemaining;
        dto.splashDamage = this.splashDamage;
        dto.effectDurationSeconds = this.effectDurationSeconds;

        return dto;
    }

    public void restoreFromDTO(ProjectileDTO dto) {
        this.row = dto.row;
        this.position.x = dto.x;
        this.position.y = dto.y;
        this.z = dto.z;
        this.speedZ = dto.speedZ;
        this.speed.x = dto.speedX;
        this.speed.y = dto.speedY;
        this.damage = dto.damage;
        this.lobbed = dto.lobbed;
        this.startX = dto.startX;
        this.maxTravelTiles = dto.maxTravelTiles;

        this.type = dto.plantProjectileType;
        this.pierceRemaining = dto.pierceRemaining;
        this.splashDamage = dto.splashDamage;
        this.effectDurationSeconds = dto.effectDurationSeconds;
    }
}
