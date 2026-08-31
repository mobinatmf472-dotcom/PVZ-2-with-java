package com.workshop.views.animators;

import com.workshop.services.HandleMapServices;
import pvz.libpvz.pam.PamPlayer;


public final class UniversalPamScale {


    private static final float MANUAL_SCALE_RATIO = 0.74f;

    private UniversalPamScale() {
    }

    public static float scaleX(PamPlayer pamPlayer, HandleMapServices mapServices) {
        return mapServices.getEntityScaleX() * MANUAL_SCALE_RATIO;
    }

    public static float scaleY(PamPlayer pamPlayer, HandleMapServices mapServices) {
        return mapServices.getEntityScaleY() * MANUAL_SCALE_RATIO;
    }
}
