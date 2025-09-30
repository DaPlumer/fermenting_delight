package net.daplumer.fermenters_delight.effects.custom;

import net.daplumer.fermenters_delight.datagen.tools.Time;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;

public class FlamingEffect extends StatusEffect {
	public FlamingEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public void onEntityDamage(ServerWorld world, LivingEntity entity, int amplifier, DamageSource source, float amount) {
		super.onEntityDamage(world, entity, amplifier, source, amount);
		if(world.getRandom().nextBetween(1,5) > 3 ) entity.setOnFireForTicks(amplifier * Time.SECOND * 2);
	}
}
