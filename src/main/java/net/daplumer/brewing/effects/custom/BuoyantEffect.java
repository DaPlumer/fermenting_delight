package net.daplumer.brewing.effects.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;

public class BuoyantEffect extends StatusEffect {
	protected BuoyantEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		if(entity.isTouchingWater()) entity.onBubbleColumnCollision(false);
		return super.applyUpdateEffect(world, entity, amplifier);

	}
}
