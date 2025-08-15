package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.mob.PiglinBruteEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Sensor.class)
public abstract class PiglinBruteTargetingMixin {
	@ModifyReturnValue(method = "testAttackableTargetPredicate", at = @At("RETURN"))
	private static boolean aBoolean(boolean original, @Local(argsOnly = true) ServerWorld world, @Local(ordinal = 0, argsOnly = true) LivingEntity entity, @Local(ordinal = 1, argsOnly = true) LivingEntity target){
		if(entity instanceof PiglinBruteEntity) return original &! target.hasStatusEffect(ModStatusEffects.GUILDED);
		return original;
	}
}
