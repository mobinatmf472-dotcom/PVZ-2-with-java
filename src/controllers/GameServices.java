package controllers;

import java.util.List;
import models.Game;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.projectile.Projectile; // فرض وجود کلاس تیر
import models.gameModels.enums.ZombieTagType;

public class CollisionService {

    private final Game game;

    public CollisionService(Game game) {
        this.game = game;
    }

    public void updateCollisions() {
        checkZombiesWithPlantsCollisions();
        checkProjectilesWithZombiesCollisions();
        checkProjectilesWithGrave();
        checkLawnMoverWithZombie();
    }

    private void checkZombiesWithPlantsCollisions() {
        Tile[][] tiles = game.getGameplay();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();

        for (Zombie zombie : zombies) {
            int row = zombie.getRow();
            int col = zombie.getColumn();

            if (col >= 0 && col < tiles.length && row >= 0 && row < tiles[0].length) {
                Plant plant = tiles[col][row].getPlant();
                if (plant != null) {
                    zombie.prepareForAttacking(plant);
                }
            }
        }
    }

    private void checkProjectilesWithZombiesCollisions() {
        List<Projectile> projectiles = game.getCurrentGameData().getProjectiles();
        List<Zombie> zombies = game.getCurrentGameData().getZombies();

        for (Projectile projectile : projectiles) {
            for (Zombie zombie : zombies) {
                if (projectile.getRow() == zombie.getRow() && isHitting(projectile, zombie)) {
                    if (zombie.hasTag(ZombieTagType.IS_JOGGLER))
                            zombie.takeDamage(projectile.getDamage());
                    //projectile.destroy();
                    break;
                }
            }
        }
    }

    public static boolean  checkZombieWithProjectile(Projectile projectile, Zombie zombie){ return false;}

    public static boolean checkPlantWithZombie(){return false;}

    private void checkProjectilesWithGrave(){}

    private void checkLawnMoverWithZombie(){}

    private boolean isHitting(Projectile projectile, Zombie zombie) {
        return projectile.getPosition().x >= zombie.getPosition().x;
    }
}
