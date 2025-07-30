package net.daplumer.brewing.utils;

import net.daplumer.brewing.alcohol.AlcoholEffect;
import net.daplumer.brewing.mixin.PlayerAlcoholQueueMixin;

public interface AlcoholDrinker {
    void addAlcoholEffect(AlcoholEffect effect);
}
