package com.workshop.models.gameModels.entities;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.Game;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.plants.Plant;
import com.workshop.models.gameModels.entities.tiles.Tile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * موجودیتِ متحرکِ «باد یخی» (فصل غارهای یخی).
 *
 * طبق طراحیِ اصلاح‌شده (به‌جای نسخه‌ی قبلی که یک‌باره روی کل ردیف یخ می‌زد)، این باد از سمتِ
 * راستِ زمین ظاهر می‌شود و دقیقاً مثلِ یک زامبی (یا مثلِ LawnMoverِ فعال) به سمتِ چپ حرکت
 * می‌کند. هر گیاهی که سرِ راهش قرار بگیرد، درست در لحظه‌ای که باد به آن می‌رسد، فقط یک واحد
 * به سطحِ یخ‌زدگی‌اش اضافه می‌شود (نه یک‌دفعه روی همه‌ی گیاهانِ ردیف)؛ هر گیاه فقط یک‌بار توسطِ
 * همینِ باد یخ می‌زند، حتی اگر باد چند فریم روی همان ستون بماند.
 *
 * چون خودِ باد روی کل ردیف حرکت می‌کند، انیمیشنش هم (در IceWindAnimator) یک اسپرایتِ
 * ثابت‌اندازه است که همراهِ موقعیتِ لحظه‌ایِ باد کشیده می‌شود (مثلِ چمن‌زنِ فعال)، نه چیزی که
 * روی عرضِ کل ردیف استرچ/کشیده شود.
 */
public class IceWind extends Entity implements Moveable {

    private final int row;
    // مثلِ LawnMover: واحدِ سرعت طبقِ قراردادِ همین پروژه به‌صورت per-tick است و در update() با
    // Game.TICKS_PER_SECOND به واحدِ ثانیه تبدیل می‌شود
    private final float speed;
    private boolean isDestroyed = false;

    // گیاه‌هایی که این باد از رویشان رد شده و یک‌بار یخ‌زده‌اند — تا هیچ گیاهی دوبار توسطِ
    // همینِ باد یخ نزند
    private final Set<Plant> frozenPlants = new HashSet<>();

    public IceWind(int row, float speed) {
        this.row = row;
        this.speed = speed;
        // شروع از بیرونِ لبه‌ی راستِ زمین، حرکت به سمتِ چپ — دقیقاً مثلِ زامبی‌ای که تازه اسپاون شده
        this.position = new Vector2(Game.TOTAL_COLS * 100f, row * 100f + 50f);
    }

    public int getRow() {
        return row;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    @Override
    public void update(float delta) {
        if (isDestroyed || position == null) return;

        // دقیقاً مثلِ LawnMover: سرعتِ per-tick با Game.TICKS_PER_SECOND به حرکتِ نرمِ مستقل از
        // فریم‌ریت تبدیل می‌شود؛ اینجا به سمتِ چپ (منفی) حرکت می‌کند
        changePosition(new Vector2(-speed * Game.TICKS_PER_SECOND * delta, 0));

        freezePlantsInPath();

        if (position.x < -100f) {
            isDestroyed = true;
            removeFromGame();
        }
    }

    // هر گیاهی که بادِ یخی از رویش رد شده (یعنی موقعیتِ فعلیِ باد از مرکزِ آن گیاه گذشته یا رویش
    // رسیده) و هنوز توسطِ همینِ باد یخ نزده، دقیقاً یک واحد به سطحِ یخ‌زدگی‌اش اضافه می‌شود
    private void freezePlantsInPath() {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        for (int col = 0; col < Game.PLAYABLE_COLS; col++) {
            Tile tile = gameData.findTile(row, col);
            if (tile == null) continue;

            for (Plant plant : new ArrayList<>(tile.getPlants())) {
                if (frozenPlants.contains(plant)) continue;
                if (plant.getPosition() == null) continue;

                if (position.x <= plant.getPosition().x) {
                    plant.increaseFreezeLevel();
                    frozenPlants.add(plant);
                }
            }
        }
    }
}
