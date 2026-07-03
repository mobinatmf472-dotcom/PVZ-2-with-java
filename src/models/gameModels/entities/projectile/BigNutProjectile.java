package models.gameModels.entities.projectile;

public class BigNutProjectile extends PlantProjectile {
    PlantProjectile plantProjectile;
    BigNutProjectile(PlantProjectile plantProjectile) {
        this.plantProjectile = plantProjectile;
        this.damage = 20 * plantProjectile.damage;
    }
}
