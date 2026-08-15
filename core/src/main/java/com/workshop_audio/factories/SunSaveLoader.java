package com.workshop.factories;

import com.workshop.ObjectDTO.SunDTO;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.entities.Sun;
import com.workshop.models.gameModels.entities.tiles.Tile;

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
