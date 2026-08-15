package com.workshop.models.gameModels.entities;

import com.workshop.models.gameModels.effects.Effect;

import java.util.ArrayList;
import java.util.List;

public class CombatLivings extends Living{
    protected final List<Effect> effects= new ArrayList<>();

    protected CombatLivings(int firstHp) {
        super(firstHp);
    }

    @Override
    public String update(float delta) {
        return "";
    }

    public List<Effect> getEffects() {
        return effects;
    }

    public void removeEffect(Effect effect){
        effects.remove(effect);
    }

    public void addEffect(Effect effect){
        effects.add(effect);
    }

    protected void updateEffects(float delta){
        if (effects != null) {
            for (int index = effects.size() - 1; index >= 0; index--) {
                effects.get(index).update(this, delta);
            }
        }
    }

}
