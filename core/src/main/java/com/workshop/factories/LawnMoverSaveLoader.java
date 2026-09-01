package com.workshop.factories;

import com.workshop.ObjectDTO.LawnMoverDTO;
import com.workshop.models.gameModels.entities.LawnMover;

import java.util.ArrayList;
import java.util.List;

public class LawnMoverSaveLoader {

    public List<LawnMover> createRestoredLawnMovers(List<LawnMoverDTO> savedMoverDtos) {
        List<LawnMover> restoredMovers = new ArrayList<>();

        if (savedMoverDtos == null || savedMoverDtos.isEmpty()) {
            return restoredMovers;
        }

        for (LawnMoverDTO dto : savedMoverDtos) {
            LawnMover mover = LawnMoverFactory.createLawnMover(dto.line, dto.speed);

            mover.restoreFromDTO(dto);

            restoredMovers.add(mover);
        }

        return restoredMovers;
    }
}
