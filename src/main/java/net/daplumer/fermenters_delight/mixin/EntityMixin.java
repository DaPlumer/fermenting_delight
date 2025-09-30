package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.daplumer.fermenters_delight.effects.ModStatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMixin{
	@ModifyReturnValue(method = "bypassesLandingEffects", at = @At(value = "RETURN"))
	private boolean injected(boolean original) {
		if ((Object) this instanceof LivingEntity livingEntity) {
			original |= livingEntity.hasStatusEffect(ModStatusEffects.SILENT);
		}
		return original;
	}

	@ModifyReturnValue(method = "bypassesSteppingEffects", at = @At(value = "RETURN"))
	private boolean injected2(boolean original) {
		if ((Object) this instanceof LivingEntity livingEntity) {
			original |= livingEntity.hasStatusEffect(ModStatusEffects.SILENT);
		}
		return original;
	}
	@ModifyReturnValue(method = "canClimb", at = @At("RETURN"))
	boolean aVoid(boolean original){

		return original || ((Object) this instanceof LivingEntity livingEntity && livingEntity.hasStatusEffect(ModStatusEffects.CLIMBING));
	}
}
