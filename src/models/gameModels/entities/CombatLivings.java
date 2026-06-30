package models.gameModels.entities;

import models.gameModels.effects.Effect;

import java.util.ArrayList;
import java.util.List;

public class CombatLivings extends Living{
    protected final List<Effect> effects= new ArrayList<>();

    public List<Effect> getEffects() {
        return effects;
    }

    public void removeEffect(Effect effect){
        effects.remove(effect);
    }

    public void addEffect(Effect effect){
        effects.add(effect);
    }

    protected void updateEffects(){
        if (effects != null) {
            for (int i = effects.size() - 1; i >= 0; i--) {
                effects.get(i).update(this);
            }
        }
    }
}
