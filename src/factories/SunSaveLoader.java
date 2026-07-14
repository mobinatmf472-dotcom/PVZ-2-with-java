package factories;

import ObjectDTO.SunDTO;
import models.gameModels.CurrentGameData;
import models.gameModels.entities.Sun;
import models.gameModels.entities.tiles.Tile;

import java.util.List;

public class SunSaveLoader {
    public void createRestoredSuns(List<SunDTO> savedSunDtos, CurrentGameData data) {
        if (savedSunDtos == null || savedSunDtos.isEmpty() || data == null) return;
        for (SunDTO dto : savedSunDtos) {
            Sun rawSun = SunFactory.createRawSunForLoad();
            Tile targetTile = data.findTile(dto.row, dto.col);
            if (targetTile != null) {
                rawSun.setTile(targetTile);
                if (!targetTile.getSuns().contains(rawSun)) targetTile.addSun(rawSun);
            }
            rawSun.restoreFromDTO(dto);
            data.registerEntity(rawSun);
        }
    }
}
