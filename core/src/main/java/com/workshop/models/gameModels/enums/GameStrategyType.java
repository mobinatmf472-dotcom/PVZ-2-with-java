package com.workshop.models.gameModels.enums;

import com.workshop.models.Game;
import com.workshop.models.gameStrategies.AncientEgyptStrategy;
import com.workshop.models.gameStrategies.DarkAgeStrategy;
import com.workshop.models.gameStrategies.FrozenLandStrategy;
import com.workshop.models.gameStrategies.GameStrategy;
import com.workshop.models.gameStrategies.NormalGame;
import com.workshop.models.gameStrategies.WaterWaveStrategy;
import com.workshop.models.gameStrategies.miniGames.IZombie;
import com.workshop.models.gameStrategies.miniGames.VaseBreaker;
import com.workshop.models.gameStrategies.miniGames.WallNutBowling;
import com.workshop.models.gameStrategies.miniGames.Zombotany;
import com.workshop.models.gameStrategies.miniGames.Beghouled;

public enum GameStrategyType {

    NORMAL {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new NormalGame(game);
        }
    },

    ANCIENT_EGYPT {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new AncientEgyptStrategy(game);
        }
    },

    DARK_AGE {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new DarkAgeStrategy(game);
        }
    },

    FROZEN_LAND {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new FrozenLandStrategy(game);
        }
    },

    WATER_WAVE {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new WaterWaveStrategy(game);
        }
    },
    I_ZOMBIE {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new IZombie(game);
        }
    },

    // مسابقه‌ی دونفره‌ی I, Zombie (فاز ۳): میزبان=گیاه‌ها شبیه‌سازی می‌کند، حریف=زامبی‌ها
    I_ZOMBIE_VERSUS {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new com.workshop.models.gameStrategies.miniGames.IZombieVersus(game);
        }
    },
    WALL_NUT_BOWLING {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new WallNutBowling(game);
        }
    },
    VASE_BREAKER {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new VaseBreaker(game);
        }
    },
    ZOMBOTANY {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new Zombotany(game);
        }
    },

    BEGHOULED {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new Beghouled(game);
        }
    };

    public abstract GameStrategy createStrategy(Game game);
}
