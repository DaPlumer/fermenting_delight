package net.daplumer.brewing.alcohol;

import net.daplumer.brewing.alcohol.effects.HangoverEffect;

public interface AlcoholDrinker {
    void addAlcoholEffect(HangoverEffect effect);
}
