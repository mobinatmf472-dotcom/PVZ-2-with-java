package models.gameModels.entities.zombies.zombieAbilities;

import models.GeneralApp;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.ArmorType;
import models.gameModels.enums.ZombieType;

/**
 * Barrel Roller Zombie (per the doc):
 * - The barrel is modeled as the BARREL armor, so it absorbs damage before the zombie.
 * - If the barrel breaks while the zombie is alive, two imps appear in the current row
 *   at the zombie's position and move toward the house.
 * - If the zombie dies before the barrel breaks, Zombie.dying() leaves a standalone
 *   BARREL on the field (projectiles hit it, zombies pass through it).
 */
public class BarrelRoll implements ZombieAbility {

    private final Zombie self;
    private boolean impsReleased = false;

    public BarrelRoll(Zombie self) {
        this.self = self;
    }

    @Override
    public void update() {
        if (impsReleased || self == null) return;
        // Barrel armor gone while the zombie is still alive -> the barrel broke
        if (!self.getArmors().contains(ArmorType.BARREL)) {
            impsReleased = true;
            releaseImps(self.getRow(), self.getColumn());
        }
    }

    /** Per the doc: when the barrel breaks, two imps spawn in that row and move toward the house. */
    public static void releaseImps(int row, int col) {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;
        for (int i = 0; i < 2; i++) {
            Zombie imp = new Zombie(ZombieType.IMP, col * 100f, row * 100f);
            gameData.spawnZombie(imp);
        }
        models.gameModels.CurrentGameData.postMessage(String.format("The barrel broke! Two imps appeared at (%d, %d)", col, row));
    }
}
