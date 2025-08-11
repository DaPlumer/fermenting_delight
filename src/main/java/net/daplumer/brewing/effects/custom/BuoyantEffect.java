package net.daplumer.brewing.effects.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class BuoyantEffect extends StatusEffect {
	public BuoyantEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		if(entity.isTouchingWater()){ entity.onBubbleColumnCollision(false); entity.velocityModified = true; entity.velocityDirty = true;}
		return super.applyUpdateEffect(world, entity, amplifier);

	}


	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return true;
	}
}
