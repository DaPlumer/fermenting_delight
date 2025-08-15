package net.daplumer.brewers_delight.alcohol.effects;

import net.minecraft.entity.player.PlayerEntity;

public record AlcoholEffectContext(Integer duration, PlayerEntity user) {
	public static AlcoholEffectContext of(int duration, PlayerEntity user){
		return new AlcoholEffectContext(duration, user);
	}
}
