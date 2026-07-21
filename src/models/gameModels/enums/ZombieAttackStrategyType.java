package models.gameModels.enums;

import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.*;

public enum ZombieAttackStrategyType {
    BITE {
        @Override
        public AttackStrategy createStrategy(int eatDps) {
            return new Bite(10, eatDps);
        }
    },
    KILL {
        @Override
        public AttackStrategy createStrategy(int eatDps) {
            return new Kill(15);
        }
    };

    public abstract AttackStrategy createStrategy(int eatDps);
}
