package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracked;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.util.Nameable;
import net.minecraft.world.entity.EntityLike;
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
