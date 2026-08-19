package com.workshop.models.gameStrategies;

import com.workshop.factories.ZombieFactory;
import com.workshop.models.gameChapters.FrozenCavesChapter;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.effects.ZombieFrozen;
import com.workshop.models.gameModels.entities.IceWind;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;
import com.workshop.models.gameModels.entities.zombies.Zombie;
import com.workshop.models.gameModels.enums.Direction;
import com.workshop.models.gameModels.enums.PlantTag;
import com.workshop.models.gameModels.enums.TileType;
import com.workshop.models.gameModels.enums.ZombieType;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class FrozenLandStrategy extends NormalGame {

    private final Map<Zombie, String> lastSlipTile = new HashMap<>();
    // آخرین x ذخیره‌شده‌ی هر زامبی روی تایلِ لیز — برای تشخیصِ لحظه‌ی دقیقی که از وسطِ تایل رد شده (نه صرفاً ورود به مرزِ تایل)
    private final Map<Zombie, Float> lastSlipCheckX = new HashMap<>();

    public FrozenLandStrategy(Game game) {
        super(game);
    }

    @Override
    public void setUpSurrounding() {
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        int[][] positions = FrozenCavesChapter.getFrozenZombiePositions(game.getChapterLevel());
        for (int[] pos : positions) {
            Tile tile = gameData.findTile(pos[0], pos[1]);
            if (tile == null) continue;

            Zombie zombie = ZombieFactory.createNewZombie(ZombieType.DEFAULT, tile);
            zombie.addEffect(new ZombieFrozen(FrozenCavesChapter.STARTING_ZOMBIE_ICE_DURATION_SECONDS));
            gameData.spawnZombie(zombie);
        }
    }

    @Override
    // با شروع هر موج منطق ویژه‌ی سرزمین یخی را اجرا می‌کند
    protected void onWaveStart() {
        if (ThreadLocalRandom.current().nextInt(100) >= FrozenCavesChapter.ICY_WIND_CHANCE_PERCENT) return;

        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        int rowCount = ThreadLocalRandom.current().nextInt(1, FrozenCavesChapter.ICY_WIND_MAX_ROWS + 1);
        Set<Integer> rows = new HashSet<>();
        while (rows.size() < rowCount) {
            rows.add(ThreadLocalRandom.current().nextInt(Game.ROWS));
        }

        for (int row : rows) {
            // باد یخی دیگر یک‌باره همه‌ی گیاهانِ ردیف را یخ نمی‌زند؛ به‌جایش یک موجودیتِ متحرک
            // ثبت می‌شود که خودش مثلِ زامبی از سمتِ راستِ زمین به چپ حرکت می‌کند و هر گیاهی که
            // سرِ راهش برسد را دقیقاً یک‌بار یخ می‌زند — نگاه کنید به IceWind.update/freezePlantsInPath
            gameData.registerEntity(new IceWind(row, FrozenCavesChapter.ICY_WIND_SPEED));
        }
    }

    @Override
    // هر فریم منطق ویژه‌ی سرزمین یخی مثل یخ‌زدگی را اجرا می‌کند
    public void onTick(float delta) {
        super.onTick(delta);
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        for (Zombie zombie : new ArrayList<>(gameData.getZombies())) {
            if (zombie.getType() == ZombieType.DODO) continue;

            Tile tile = zombie.getTile();
            if (tile == null) continue;

            if (tile.getType() != TileType.SLIPPERY) {
                lastSlipTile.remove(zombie);
                lastSlipCheckX.remove(zombie);
                continue;
            }

            String key = tile.getRow() + ":" + tile.getCol();
            if (key.equals(lastSlipTile.get(zombie))) continue;

            Vector2 position = zombie.getPosition();
            if (position == null) continue;

            // سرخوردن باید دقیقاً وقتی اتفاق بیفتد که زامبی به وسطِ تایلِ لیز رسیده باشد
            // (col*100+50)، نه همین که واردِ مرزِ تایل شده باشد؛ برای همین به‌جای واکنشِ فوری به ورودِ
            // تایل، حرکتِ زامبی نسبت به این نقطه‌ی وسط دنبال می‌شود و فقط وقتی که بینِ این فریم و فریمِ
            // قبلی از آن نقطه رد شده (یا دقیقاً رویش افتاده) عملِ سرخوردن اجرا می‌شود
            float tileCenterX = tile.getCol() * 100f + 50f;
            float previousX = lastSlipCheckX.containsKey(zombie) ? lastSlipCheckX.get(zombie) : position.x;
            lastSlipCheckX.put(zombie, position.x);

            boolean reachedCenter = (previousX - tileCenterX) == 0f
                    || Math.signum(previousX - tileCenterX) != Math.signum(position.x - tileCenterX);
            if (!reachedCenter) continue;

            lastSlipTile.put(zombie, key);

            int newRow = zombie.getRow() + (tile.getSlipDirection() == Direction.DOWN ? 1 : -1);
            if (newRow < 0) newRow = 0;
            if (newRow >= Game.ROWS) newRow = Game.ROWS - 1;
            if (newRow == zombie.getRow()) continue;

            zombie.setRow(newRow);
            if (zombie.getPosition() != null) {
                // حفظ قرارداد مرکز تایل بعد از تعویض ردیف روی کف‌لیز (+50)
                zombie.getPosition().y = newRow * 100 + 50;
            }
        }
    }

    @Override
    public void handleSurroundingEffect(float delta) {
        super.handleSurroundingEffect(delta);
        CurrentGameData gameData = game.getCurrentGameData();
        if (gameData == null) return;

        for (int row = 0; row < Game.ROWS; row++) {
            for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
                Tile tile = gameData.findTile(row, col);
                if (tile == null) continue;

                for (Plant plant : new ArrayList<>(tile.getPlants())) {
                    if (!plant.isFullyFrozen()) continue;
                    if (hasFireNeighbor(gameData, row, col)) {
                        plant.getFrozenEffect().damageIce(plant, (int) (FrozenCavesChapter.FIRE_MELT_DAMAGE_PER_TICK* delta * 10.0f));
                    }
                }
            }
        }
    }

    private boolean hasFireNeighbor(CurrentGameData gameData, int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int rowIndex = row + dr;
                int colIndex = col + dc;
                if (rowIndex < 0 || rowIndex >= Game.ROWS || colIndex < 0 || colIndex >= Game.PLAYABLE_COLS) continue;

                Tile tile = gameData.findTile(rowIndex, colIndex);
                if (tile == null) continue;
                for (Plant plant : tile.getPlants()) {
                    if (plant.hasTag(PlantTag.FIRE)) return true;
                }
            }
        }
        return false;
    }
}
