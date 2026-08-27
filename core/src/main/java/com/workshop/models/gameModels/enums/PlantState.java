package com.workshop.models.gameModels.enums;

public enum PlantState {
    DEAD,
    ACTIONING,
    HIT,
    FOOD_EFFECTING,
    // حالتِ نمایشِ انیمیشنِ ورود (intro) بلافاصله بعد از کاشته‌شدنِ مینت‌ها؛ بعد از اتمامِ
    // مدتِ INTRO ناپدید می‌شوند (نگاه کنید به Plant.updateStateAction)
    INTRO,
    OUT,
    IDLE;
}
