package net.daplumer.fermenters_delight.effects.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class HeavyEffect extends StatusEffect {

	public HeavyEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		if(entity.isTouchingWater()){
			Vec3d vec3d = entity.getVelocity();
			entity.setVelocity(vec3d.x, Math.max(-0.7, vec3d.y - 0.06), vec3d.z);
			entity.onLanding();
			entity.velocityModified = true;
			entity.velocityDirty = true;
		}
		return super.applyUpdateEffect(world, entity, amplifier);
		}


	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return true;
	}
}
