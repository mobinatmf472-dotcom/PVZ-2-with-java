package com.workshop.views.animators;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * visibility map برای PAM.
 * پارتیکل‌های پیش‌فرض‌مرئی (مثل torch_end_lit / sideburn1 / barrel / imp) با put(name, false)
 * مخفی نمی‌شوند، چون libPVZ معمولاً فقط کلیدهای true را برای «نشان دادنِ پارت مخفی» می‌خواند.
 * این نقشه هنگام lookupِ هر پارت (get / containsKey / getOrDefault) اگر نام پارت شامل
 * یکی از رشته‌های hide باشد false برمی‌گرداند تا همان فریم واقعاً کشیده نشود.
 */
public final class ZombiePartVisibility extends HashMap<String, Boolean> {

    private final List<String> hideIfContains = new ArrayList<>();
    private final List<String> dontHideIfContains = new ArrayList<>();

    public ZombiePartVisibility hideContaining(String substring) {
        if (substring != null && !substring.isEmpty()) {
            hideIfContains.add(substring.toLowerCase(Locale.ROOT));
        }
        return this;
    }
    public ZombiePartVisibility hideContaining(String substring,String notSubstring) {
        if (substring != null && !substring.isEmpty()) {
            hideIfContains.add(substring.toLowerCase(Locale.ROOT));
            dontHideIfContains.add(notSubstring);
        }
        return this;
    }

    private boolean shouldHide(Object key) {
        if (!(key instanceof String)) return false;
        String name = ((String) key).toLowerCase(Locale.ROOT);
        for (String needle : hideIfContains) {
            int flag=1;
            if (name.contains(needle)){
                for(String needle2: dontHideIfContains) {
                    if (name.contains(needle2))
                        flag=0;
                }
                if (flag==1)
                    return true;
            }
        }
        return false;
    }

    @Override
    public Boolean get(Object key) {
        if (shouldHide(key)) return Boolean.FALSE;
        return super.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        if (shouldHide(key)) return true;
        return super.containsKey(key);
    }

    @Override
    public Boolean getOrDefault(Object key, Boolean defaultValue) {
        if (shouldHide(key)) return Boolean.FALSE;
        return super.getOrDefault(key, defaultValue);
    }
}
