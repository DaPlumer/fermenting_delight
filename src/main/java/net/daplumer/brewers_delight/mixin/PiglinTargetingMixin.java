package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.sensor.PiglinSpecificSensor;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.entity.mob.PiglinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PiglinBrain.class)
public abstract class PiglinTargetingMixin {
	@ModifyReturnValue(method = "isWearingPiglinSafeArmor", at = @At("RETURN"))
	private static boolean aBoolean(boolean original, @Local LivingEntity entity){
		return original || entity.hasStatusEffect(ModStatusEffects.GUILDED);
	}
}
