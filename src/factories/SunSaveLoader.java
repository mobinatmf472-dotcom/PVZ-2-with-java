package factories;

import ObjectDTO.SunDTO;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;

import java.util.List;

public class SunSaveLoader {

    public void createRestoredSuns(List<SunDTO> savedSunDtos, GameGrid gameGrid) {
        if (savedSunDtos == null || savedSunDtos.isEmpty()) {
            return;
        }

        for (SunDTO dto : savedSunDtos) {
            // ۱. ساخت خورشید خام از فکتوری (که خودش را در لیست کل بازی ثبت می‌کند)
            Sun rawSun = SunFactory.createRawSunForLoad();

            // ۲. پیدا کردن تایل متناظر از زمین بازی
            Tile targetTile = gameGrid.getTile(dto.row, dto.col);
            if (targetTile != null) {
                // ۳. تزریق تایل واقعی به خورشید لود شده
                rawSun.setTile(targetTile);

                // ۴. اضافه کردن خورشید به لیست خورشیدهای اختصاصی آن تایل
                targetTile.addSun(rawSun);
            }

            // ۵. اعمال استیت‌های دقیق (سرعت، لایف‌تایم، پوزیشن پیکسلی و غیره) و اورراید پوزیشن پیش‌فرض
            rawSun.restoreFromDTO(dto);
        }
}
}
