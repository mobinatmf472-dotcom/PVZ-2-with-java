package com.workshop.views.pam;

import com.workshop.models.Vase;

/** نگاشت نوع کوزه (Vase.Type) به اسپرایت واقعی بازی (دسته‌ی VASEBREAKER). */
public class VaseAssets {
    public static String pathFor(Vase.Type type) {
        String name = switch (type) {
            case PLANT_VASE -> "VASE_GREEN";
            case GARGANTUAR_VASE -> "VASE_GARGANTUAR";
            default -> "VASE_BROWN";
        };
        return "768/FULL/VASEBREAKER/" + name + "/" + name + ".PAM";
    }
}
