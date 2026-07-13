package factories;

import ObjectDTO.ZombieDTO;
import factories.ZombieFactory;
import models.gameModels.entities.zombies.Zombie;

import java.util.ArrayList;
import java.util.List;

/**
 * دریافت لیستی از DTOهای زامبی، ساخت نمونه‌های زنده و بازگردانی دقیق استیت‌ها و پوزیشن‌های پیکسلی آن‌ها.
 * @param savedZombieDtos لیست اطلاعات زامبی‌ها که از فایل JSON خوانده شده است
 * @return لیستی از زامبی‌های احیا شده و کاملاً آماده برای ورود به ارتش زمین مسابقه
 */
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

            // ۲. جادوی بازیابی: اعمال جان، وضعیت زره‌ها، استیت و جایگزینی موقعیت پیکسلی x و y سیو شده
            rawZombie.restoreFromDTO(dto);

            // ۳. اضافه کردن زامبی احیا شده به لیست نهایی خروجی
            restoredZombies.add(rawZombie);
        }

        return restoredZombies;
    }
}
