package models.gameModels.enums;

import models.gameModels.entities.zombies.zombieStrategies.attackStrategies.*;

public enum ZombieAttackStrategyType {
    BITE {
        @Override
        public AttackStrategy createStrategy(int eatDps) {
            // کول‌داون ۱۰ تیک = ۱ ثانیه؛ پس دمیج هر گاز = EatDPS اکسل
            return new Bite(10, eatDps);
        }
    },
    KILL {
        @Override
        public AttackStrategy createStrategy(int eatDps) {
            // فرض: ۱۵ تیک برای انیمیشن له کردن یا کشتن درجا
            return new Kill(15);
        }
    };

    public abstract AttackStrategy createStrategy(int eatDps);
}
