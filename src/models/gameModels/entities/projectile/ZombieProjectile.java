package models.gameModels.entities.projectile;

import ObjectDTO.ProjectileDTO;
import models.gameModels.Vec2;
import models.gameModels.entities.zombies.Zombie;

/**
 * پرتابه زامبی‌ها (مثل Hunter و Octopus).
 * به سمت چپ (سمت گیاهان) حرکت می‌کند؛ سرعت x منفی است.
 * ثبت/حذف خودکار در CurrentGameData از طریق کلاس پایه Projectile انجام می‌شود.
 */
public class ZombieProjectile extends Projectile {

    private static final float STRAIGHT_SPEED = -8f; // تیر مستقیم
    private static final float LOBBED_SPEED = -5f;   // تیر منجنیقی

    private final Zombie thrower;
    private float targetX = -1; // نقطه فرود برای تیر منجنیقی (-1 یعنی تعیین نشده)

    public ZombieProjectile(Zombie thrower, int damage, boolean lobbed) {
        super(thrower != null ? thrower.getRow() : 0,
                thrower != null && thrower.getPosition() != null
                        ? thrower.getPosition()
                        : new Vec2(8 * TILE_SIZE, thrower != null ? thrower.getRow() * TILE_SIZE : 0),
                damage,
                lobbed);
        this.thrower = thrower;
        setSpeed(new Vec2(lobbed ? LOBBED_SPEED : STRAIGHT_SPEED, 0));
    }

    public ZombieProjectile(int row, Vec2 startPosition, int damage, boolean lobbed) {
        super(row, startPosition != null ? startPosition : new Vec2(8 * TILE_SIZE, row * TILE_SIZE), damage, lobbed);
        this.thrower = null;
        setSpeed(new Vec2(lobbed ? LOBBED_SPEED : STRAIGHT_SPEED, 0));
    }

    /** برای پرتابه منجنیقی: تعیین نقطه فرود روی x مشخص */
    public void setTargetX(float targetX) {
        this.targetX = targetX;
    }

    public float getTargetX() {
        return targetX;
    }

    public Zombie getThrower() {
        return thrower;
    }

    @Override
    public String update() {
        String output = updatePhysics();

        // تیر منجنیقی: وقتی به x هدف رسید، همان‌جا فرود بیاید
        if (!isDestroyed() && isLobbed() && targetX >= 0
                && getPosition() != null && getPosition().x <= targetX) {
            getPosition().x = targetX;
            z = Z_GROUND;
            speedZ = 0f;
        }
        return output;
    }

    // ================== متدهای سیستم ذخیره‌سازی و بازیابی (Save/Load) ==================

    public ProjectileDTO toDTO() {
        ProjectileDTO dto = new ProjectileDTO();
        dto.isPlantProjectile = false;

        // مقادیر کلاس پدر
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

        // مقادیر مخصوص زامبی
        dto.targetX = this.targetX;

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

        this.targetX = dto.targetX;
    }
}
