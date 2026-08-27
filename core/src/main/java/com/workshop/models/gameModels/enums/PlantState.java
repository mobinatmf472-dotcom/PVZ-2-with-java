package com.workshop.models.gameModels.enums;

public enum PlantState {
    DEAD,
    ACTIONING,
    HIT,
    FOOD_EFFECTING,
    // حالتِ کوتاهِ نمایشِ انیمیشنِ ورود (intro) بلافاصله بعد از کاشته‌شدنِ مینت‌ها؛ بعد از اتمامِ
    // مدتِ INTRO خودش به IDLE برمی‌گردد (نگاه کنید به Plant.updateStateAction)
    INTRO,
    IDLE;
}
