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
            // ۱. تولید ماشین خام توسط فکتوری
            LawnMover mover = LawnMoverFactory.createLawnMover(dto.line, dto.speed);

            // ۲. تزریق موقعیت پیکسلی، وضعیت فعال بودن یا مصرف شدن ماشین از روی DTO
            mover.restoreFromDTO(dto);

            // ۳. افزودن به لیست نهایی جهت تحویل به سیستم چیدمان صحنه
            restoredMovers.add(mover);
        }

        return restoredMovers;
    }
}
