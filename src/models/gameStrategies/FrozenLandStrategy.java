package models.gameStrategies;

import factories.ZombieFactory;
import models.gameChapters.FrozenCavesChapter;
import models.Game;
import models.gameModels.CurrentGameData;
import models.gameModels.effects.ZombieFrozen;
import models.gameModels.entities.plants.Plant;
import models.gameModels.entities.tiles.Tile;
import models.gameModels.entities.zombies.Zombie;
import models.gameModels.enums.Direction;
import models.gameModels.enums.PlantTag;
import models.gameModels.enums.TileType;
import models.gameModels.enums.ZombieType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * استراتژی فصل غارهای یخی — طبق داک:
 * - باد یخی: در شروع بعضی موج‌ها، یک یا چند ردیف باد یخی می‌خورند و سطح یخ‌زدگی
 *   گیاهانشان (به جز گیاهان آتشین) یکی زیاد می‌شود
 * - زمین لیز: زامبی با رسیدن به خانه لیز، یک ردیف در جهت ثابت آن خانه سر می‌خورد (دودو پرواز می‌کند و لیز نمی‌خورد)
 * - زامبی‌های یخ‌زده ابتدای مرحله که بعد از مدتی آزاد می‌شوند
 * - گیاه آتشین مجاور، یخ گیاهان کاملا یخ‌زده را ذره‌ذره آب می‌کند
 *
 * (بی‌اثر بودن تیر یخی روی زامبی‌ها در CollisionService با چک GameStrategyType.FROZEN_LAND هندل شده)
 */
public class FrozenLandStrategy extends NormalGame {

    /** برای اینکه زامبی روی یک خانه لیز فقط یک بار لیز بخورد: آخرین خانه لیزی که رویش لیز خورده */
    private final Map<Zombie, String> lastSlipTile = new HashMap<>();

    public FrozenLandStrategy(Game game) {
        super(game);
    }

    /** زامبی‌های یخ‌زده ابتدای مرحله (طبق داک: بعد از مدتی یخشان باز می‌شود و راه می‌افتند) */
    @Override
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        int[][] positions = FrozenCavesChapter.getFrozenZombiePositions(game.getChapterLevel());
        for (int[] pos : positions) {
            Tile tile = gameData.findTile(pos[0], pos[1]);
            if (tile == null) continue;

            // نوع زامبی یخ‌زده اول مرحله ساده انتخاب شده // to complete
            Zombie zombie = ZombieFactory.createNewZombie(ZombieType.DEFAULT, tile);
            zombie.addEffect(new ZombieFrozen(FrozenCavesChapter.STARTING_ZOMBIE_ICE_DURATION_TICKS));
            gameData.spawnZombie(zombie);
        }
    }

    /** باد یخی در شروع بعضی موج‌ها */
    @Override
    protected String onWaveStart() {
        if (ThreadLocalRandom.current().nextInt(100) >= FrozenCavesChapter.ICY_WIND_CHANCE_PERCENT) return "";

        StringBuilder result = new StringBuilder();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return "";

        // تعداد و انتخاب ردیف‌های باد یخی تصادفی است // to complete
        int rowCount = ThreadLocalRandom.current().nextInt(1, FrozenCavesChapter.ICY_WIND_MAX_ROWS + 1);
        Set<Integer> rows = new HashSet<>();
        while (rows.size() < rowCount) {
            rows.add(ThreadLocalRandom.current().nextInt(Game.ROWS));
        }

        for (int row : rows) {
            result.append(String.format("An icy wind hit row %d!%n", row));
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null) continue;
                for (Plant plant : new ArrayList<>(tile.getPlants())) {
                    plant.increaseFreezeLevel(); // گیاهان آتشین داخل همین متد مستثنا می‌شوند
                    if (plant.isFullyFrozen()) {
                        result.append(String.format("%s at (%d,%d) is fully frozen!%n",
                                plant.getPlantType().getPlantName(), row, col));
                    }
                }
            }
        }
        return result.toString();
    }

    /** زمین لیز: هر تیک چک می‌شود زامبی تازه به خانه لیز رسیده یا نه */
    @Override
    public void onTick() {
        super.onTick();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            // طبق داک: دودو با پرواز از روی خانه‌های لیز رد می‌شود
            if (zombie.getType() == ZombieType.DODO) continue;

            Tile tile = zombie.getTile();
            if (tile == null) continue;

            if (tile.getType() != TileType.SLIPPERY) {
                lastSlipTile.remove(zombie);
                continue;
            }

            // روی هر خانه لیز فقط یک بار لیز می‌خورد
            String key = tile.getRow() + ":" + tile.getCol();
            if (key.equals(lastSlipTile.get(zombie))) continue;
            lastSlipTile.put(zombie, key);

            int newRow = zombie.getRow() + (tile.getSlipDirection() == Direction.DOWN ? 1 : -1);
            if (newRow < 0) newRow = 0;
            if (newRow >= Game.ROWS) newRow = Game.ROWS - 1;
            if (newRow == zombie.getRow()) continue; // لب زمین بود، جایی برای لیز خوردن نیست // to complete

            zombie.setRow(newRow);
            if (zombie.getPosition() != null) {
                zombie.getPosition().y = newRow * 100;
            }
        }
    }

    /** گیاه آتشین مجاور (۸ خانه اطراف)، یخ گیاهان کاملا یخ‌زده را ذره‌ذره آب می‌کند */
    @Override
    public void handleSurroundingEffect() {
        super.handleSurroundingEffect();
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null) continue;

                for (Plant plant : new ArrayList<>(tile.getPlants())) {
                    if (!plant.isFullyFrozen()) continue;
                    if (hasFireNeighbor(gameData, row, col)) {
                        plant.getFrozenEffect().damageIce(plant, FrozenCavesChapter.FIRE_MELT_DAMAGE_PER_TICK);
                    }
                }
            }
        }
    }

    /** آیا در ۸ خانه مجاور، گیاهی با تگ FIRE هست؟ */
    private boolean hasFireNeighbor(CurrentGameData gameData, int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = row + dr;
                int c = col + dc;
                if (r < 0 || r >= Game.ROWS || c < 0 || c >= Game.PLAYABLE_COLS) continue;

                Tile tile = gameData.findTile(r, c);
                if (tile == null) continue;
                for (Plant p : tile.getPlants()) {
                    if (p.hasTag(PlantTag.FIRE)) return true;
                }
            }
        }
        return false;
    }
}
