package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

import com.workshop.models.GeneralApp;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;

public class StealSunFromBoard extends StealSun {

    private float lastDelta = 0f;
    private Sun targetSun = null;
    private float stealingProgressSeconds = 0;

    private static final float SECONDS_REQUIRED_TO_STEAL = 3.0f;

    public StealSunFromBoard(Zombie stealer) {
        super(stealer);
    }

    private Sun findAvailableSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null || gameData.getSunsOnFloor() == null) {
            return null;
        }

        Sun nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Sun sun : new ArrayList<>(gameData.getSunsOnFloor())) {
            // خورشیدهایی که هنوز در حالِ افتادن هستند (onGround=false) هم هدف قرار می‌گیرند —
            // چه توسطِ گیاه تولید شده باشند چه نه؛ دیگر هیچ تأخیرِ حداقلی برای هدف‌گیری لازم نیست
            if (sun == null) continue;
            double distance = distanceTo(sun);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = sun;
            }
        }
        return nearest;
    }

    private double distanceTo(Sun sun) {
        if (stealer == null || stealer.getPosition() == null || sun.getPosition() == null) {
            return Double.MAX_VALUE;
        }
        double dx = stealer.getPosition().x - sun.getPosition().x;
        double dy = stealer.getPosition().y - sun.getPosition().y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    // خورشیدهای روی زمین را می‌دزدد
    public void stealSun() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData == null) return;

        if (targetSun == null) {
            Sun availableSun = findAvailableSun();
            if (availableSun != null) {
                targetSun = availableSun;
                stealingProgressSeconds = 0;
                // خورشید سرِ جایِ خودش می‌ماند و مسیرِ طبیعیِ خودش (افتادن/نشستن روی زمین) را طی
                // می‌کند؛ فقط شمارشِ انقضا/عمرِ روی‌زمینش متوقف می‌شود تا زودتر از پایانِ کاملِ این
                // اکشنِ دزدی از بین نرود. با این‌حال همچنان با کلیک روی جای فعلی‌اش قابلِ
                // جمع‌آوری توسطِ بازیکن می‌ماند
                targetSun.setBeingStolen(true);
            }
            return;
        }

        if (!gameData.getSunsOnFloor().contains(targetSun)) {
            // خورشید یا توسطِ بازیکن جمع شده یا از بین رفته؛ آزادش می‌کنیم
            targetSun.setBeingStolen(false);
            targetSun = null;
            stealingProgressSeconds = 0;
            return;
        }

        // فیکسِ باگ: تا وقتی واقعاً در حالِ دزدیدن (targetSun معتبر) است، هر فریم انیمیشنِ کارِ خاص
        // (کلیپِ ویژه‌ی Ra) را برای مدتِ کوتاهی رزرو می‌کند؛ چون این متد هر فریم صدا زده می‌شود، در
        // عمل تا پایانِ کاملِ دزدی روشن می‌ماند
        if (stealer != null) {
            stealer.triggerAbilityAnimation(0.3f);
        }

        stealingProgressSeconds += lastDelta;

        // دیگر هیچ جابه‌جاییِ اضافه‌ای روی خورشید اعمال نمی‌شود؛ خورشید مسیرِ طبیعیِ خودش را (در
        // Sun.update) طی می‌کند و فقط وقتی این اکشنِ دزدی کامل می‌شود، در پایینِ همین متد غیب
        // (حذف) خواهد شد
        if (stealingProgressSeconds >= SECONDS_REQUIRED_TO_STEAL) {
            int sunValue = targetSun.getValue();
            int col = targetSun.getTile() != null ? targetSun.getTile().getColumn() : -1;
            int row = targetSun.getTile() != null ? targetSun.getTile().getRow() : -1;

            targetSun.setBeingStolen(false);
            gameData.unregisterEntity(targetSun);
            increaseSunCount(sunValue);

            com.workshop.models.gameModels.CurrentGameData
                    .postMessage("Ra zombie stole a sun (worth " + sunValue + ") from (" + col + ", " + row + ")");

            targetSun = null;
            stealingProgressSeconds = 0;
        }
    }

    @Override
    public void returnSuns() {
        CurrentGameData gameData = GeneralApp.getCurrentGameData();
        if (gameData != null && sunCount > 0) {
            gameData.increaseSun(sunCount);
            com.workshop.models.gameModels.CurrentGameData
                    .postMessage("Ra zombie died: " + sunCount + " stolen sun returned to the player");
            sunCount = 0;
        }

        // فیکسِ باگ: اگر Ra درست وسطِ کشیدنِ یک خورشید (هنوز کامل ندزدیده) بمیرد، آن خورشید نباید
        // برای همیشه در حالتِ «در حالِ دزدیده‌شدن» (فیزیکِ افتادن/انقضا متوقف) گیر بیفتد؛ آزادش
        // می‌کنیم تا به رفتارِ عادی‌اش برگردد
        if (targetSun != null) {
            targetSun.setBeingStolen(false);
            targetSun = null;
            stealingProgressSeconds = 0;
        }
    }

    @Override
    public void update(float delta) {
        lastDelta = delta;
        stealSun();
    }
}
