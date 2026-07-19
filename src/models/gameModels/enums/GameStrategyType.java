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

/**
 * نوع استراتژی بازی — به کانستراکتور Game داده می‌شود و خود Game با this
 * استراتژی مناسب را می‌سازد (به جای ساختن استراتژی بیرون از Game و ست کردنش).
 *
 * برای هر فصل یا مرحله خاص جدید فقط یک مقدار به این enum اضافه کن
 * و createStrategy آن را بنویس؛ هیچ جای دیگری از کد لازم نیست عوض شود.
 */
public enum GameStrategyType {

    /** مرحله عادی بدون ویژگی محیطی خاص */
    NORMAL {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new NormalGame(game);
        }
    },

    /** مصر باستان: قبرهای اول مرحله + گردباد در موج آخر */
    ANCIENT_EGYPT {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new AncientEgyptStrategy(game);
        }
    },

    /** عصر تاریکی: شب بدون خورشید آسمان + قبرهای تصادفی هر موج + کاشی‌های احضار مردگان */
    DARK_AGE {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new DarkAgeStrategy(game);
        }
    },

    /** غارهای یخی: باد یخی + کاشی‌های لیز + زامبی‌های یخ‌زده اول مرحله + بی‌اثر بودن تیر یخی روی زامبی */
    FROZEN_LAND {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new FrozenLandStrategy(game);
        }
    },

    /** ساحل موج بزرگ: ستون‌های سمت راست دریا هستند و سطح آب هر موج تغییر می‌کند */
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

    /** مینی‌گیم Beghouled (ترکیب سه‌تایی) */
    BEGHOULED {
        @Override
        public GameStrategy createStrategy(Game game) {
            return new Beghouled(game);
        }
    };

    /** استراتژی مربوط به این نوع را برای یک Game مشخص می‌سازد */
    public abstract GameStrategy createStrategy(Game game);
}
