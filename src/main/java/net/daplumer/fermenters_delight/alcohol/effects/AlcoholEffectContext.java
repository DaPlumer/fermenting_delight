package net.daplumer.fermenters_delight.alcohol.effects;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.random.Random;

public record AlcoholEffectContext(Integer duration, PlayerEntity user, Random random) {
	public static AlcoholEffectContext of(int duration, PlayerEntity user){
		return new AlcoholEffectContext(duration, user, user.getRandom());
	}
}
