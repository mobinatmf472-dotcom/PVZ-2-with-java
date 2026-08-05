package com.workshop.factories;

import com.workshop.ObjectDTO.ZombieDTO;
import com.workshop.factories.ZombieFactory;
import com.workshop.models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.List;


public class ZombieSaveLoader {

    public List<Zombie> createRestoredZombies(List<ZombieDTO> savedZombieDtos) {
        List<Zombie> restoredZombies = new ArrayList<>();

        // اگر دیتایی وجود نداشت یا لیست خالی بود، لیست خالی برمی‌گردانیم
        if (savedZombieDtos == null || savedZombieDtos.isEmpty()) {
            return restoredZombies;
        }

        for (ZombieDTO dto : savedZombieDtos) {
            // ۱. گرفتن زامبی خام از فکتوری (با موقعیت پیکسلی پایه)
            Zombie rawZombie = ZombieFactory.createNewZombieForLoad(dto.zombieType);

            // ۲اعمال جان، وضعیت زره‌ها، استیت و جایگزینی موقعیت پیکسلی x و y سیو شده
            rawZombie.restoreFromDTO(dto);

            // ۳. اضافه کردن زامبی احیا شده به لیست نهایی خروجی
            restoredZombies.add(rawZombie);
        }

        return restoredZombies;
    }
}
