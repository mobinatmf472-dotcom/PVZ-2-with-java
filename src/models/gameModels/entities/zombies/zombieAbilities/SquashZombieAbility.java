package models.gameModels.entities.zombies.zombieAbilities;

import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;

public class SquashZombieAbility implements ZombieAbility {
    private Zombie zombie;

    public SquashZombieAbility(Zombie zombie) {
        this.zombie = zombie;
    }

    @Override
    public void update() {
        if (zombie == null || zombie.getHp() <= 0) return;

        // حالت اول: برخورد فیزیکی توسط موتور بازی شناسایی شده و تارگت زامبی مشخص است
        if (zombie.getTarget() instanceof Plant) {
            squash((Plant) zombie.getTarget());
            return;
        }

        // حالت دوم (سوپاپ اطمینان): زامبی روی کاشی‌ای قرار گرفته که گیاهی روی آن کاشته شده است
        Tile tile = zombie.getTile();
        if (tile != null && !tile.getPlants().isEmpty()) {
            squash(tile.getPlants().get(0));
        }
    }

    private void squash(Plant plant) {
        System.out.println("💥 Squash Zombie jumped and crushed " + plant.getClass().getSimpleName() + "!");

        plant.decreaseHP(9999);          // نابودی آنی گیاه هدف
        zombie.takeDamageDirectly(9999); // نابودی آنی خود زامبی کدو
    }
}