package net.daplumer.brewers_delight.effects.custom;

import com.google.common.base.Predicates;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.mob.HoglinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.TimeHelper;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.intprovider.UniformIntProvider;

import java.util.function.Predicate;

public class WarpedEffect extends StatusEffect {
	private static final UniformIntProvider AVOID_MEMORY_DURATION = TimeHelper.betweenSeconds(5, 20);
	public WarpedEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		entity.getWorld().getEntitiesByClass(HoglinEntity.class, Box.of(entity.getPos(),10,10,10), hoglin -> hoglin.getBrain().getOptionalRegisteredMemory(MemoryModuleType.ATTACK_TARGET).isPresent())
				.forEach(hoglin ->{
					avoid(hoglin, entity);
				});
		return true;
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return true;
	}

	private static void avoid(HoglinEntity hoglin, LivingEntity target) {
		hoglin.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
		hoglin.getBrain().forget(MemoryModuleType.WALK_TARGET);
		hoglin.getBrain().remember(MemoryModuleType.AVOID_TARGET, target, AVOID_MEMORY_DURATION.get(hoglin.getWorld().random));
		hoglin.getBrain().forget(MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER);
		hoglin.getBrain().remember(MemoryModuleType.NEAREST_REPELLENT, target.getBlockPos());
	}
}
