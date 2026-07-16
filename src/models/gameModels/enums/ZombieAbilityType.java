package models.gameModels.enums;

import models.gameModels.entities.zombies.Zombie;
import models.gameModels.entities.zombies.zombieAbilities.*;

public enum ZombieAbilityType {
    NONE { @Override public ZombieAbility createAbility(Zombie zombie) { return null; } },
    BUILD_GRAVE { @Override public ZombieAbility createAbility(Zombie zombie) { return new BuildGrave(zombie); } },
    CAT_CURSE { @Override public ZombieAbility createAbility(Zombie zombie) { return new CatCurse(zombie); } },
    DEFENCE_SPIN { @Override public ZombieAbility createAbility(Zombie zombie) { return new DefenceSpin(zombie); } },
    FISH_PLANT { @Override public ZombieAbility createAbility(Zombie zombie) { return new FishPlant(zombie); } },
    KNIGHT_ZOMBIES { @Override public ZombieAbility createAbility(Zombie zombie) { return new KnightZombies(zombie); } },

    PLAY_PIANO { @Override public ZombieAbility createAbility(Zombie zombie) { return new PlayPiano(zombie, 50); } }, // ۵۰ تیک برای کول‌داون
    STEAL_SUN_FROM_BOARD { @Override public ZombieAbility createAbility(Zombie zombie) { return new StealSunFromBoard(zombie); } },
    STEAL_SUN_FROM_PLAYER { @Override public ZombieAbility createAbility(Zombie zombie) { return new StealSunFromPlayer(zombie); } },
    THROW_IMP { @Override public ZombieAbility createAbility(Zombie zombie) { return new ThrowImp(zombie); } },
    THROW_PROJECTILE { @Override public ZombieAbility createAbility(Zombie zombie) { return new ThrowProjectile(zombie); } },
    BARREL_ROLL { @Override public ZombieAbility createAbility(Zombie zombie) { return new BarrelRoll(zombie); } },
    PEASHOOTER_ZOMBIE_ABILITY { @Override public ZombieAbility createAbility(Zombie zombie) { return new PeashooterZombieAbility(zombie); } },
    SQUASH_ZOMBIE_ABILITY {
        @Override
        public ZombieAbility createAbility(Zombie zombie) {
            return new SquashZombieAbility(zombie);
        }
    },
    JALAPENO_ZOMBIE_ABILITY {
        @Override
        public ZombieAbility createAbility(Zombie zombie) {
            return new JalapenoZombieAbility(zombie);
        }
    };

    // این متد باید خود زامبی را بگیرد تا به کلاس توانایی‌اش پاس دهد
    public abstract ZombieAbility createAbility(Zombie zombie);
}