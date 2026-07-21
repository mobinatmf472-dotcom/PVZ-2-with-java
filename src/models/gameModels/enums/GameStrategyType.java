package models.gameModels.enums;

import models.Game;
import models.gameStrategies.AncientEgyptStrategy;
import models.gameStrategies.DarkAgeStrategy;
import models.gameStrategies.FrozenLandStrategy;
import models.gameStrategies.GameStrategy;
import models.gameStrategies.NormalGame;
import models.gameStrategies.WaterWaveStrategy;
import models.gameStrategies.miniGames.IZombie;
import models.gameStrategies.miniGames.VaseBreaker;
import models.gameStrategies.miniGames.WallNutBowling;
import models.gameStrategies.miniGames.Zombotany;
import models.gameStrategies.miniGames.Beghouled;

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
