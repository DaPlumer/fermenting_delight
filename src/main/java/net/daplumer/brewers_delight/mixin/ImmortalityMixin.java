package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.entity.Attackable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;
import net.minecraft.world.waypoint.ServerWaypoint;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class ImmortalityMixin extends Entity implements Attackable, ServerWaypoint {
	@Shadow
	public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> effect);

	@Shadow
	public abstract @Nullable DamageSource getRecentDamageSource();

	public ImmortalityMixin(EntityType<?> type, World world) {
		super(type, world);
	}

	@ModifyReturnValue(method = "isDead", at = @At("RETURN"))
	private boolean aVoid(boolean original) {
		if (getRecentDamageSource() == null) return original & !hasStatusEffect(ModStatusEffects.IMMORTAL);
		if (!getRecentDamageSource().isIn(DamageTypeTags.BYPASSES_INVULNERABILITY))
			return original & !hasStatusEffect(ModStatusEffects.IMMORTAL);
		return original;
	}

	@Inject(method = "onDeath", at = @At("HEAD"), cancellable = true)
	void cancelDeath(DamageSource damageSource, CallbackInfo ci) {
		if (!damageSource.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && hasStatusEffect(ModStatusEffects.IMMORTAL))
			ci.cancel();
	}

	@ModifyConstant(method = "isAlive", constant = @Constant(floatValue = 0))
	private float isAliveInjection(float o) {
		if (hasStatusEffect(ModStatusEffects.IMMORTAL)) {
			if (getRecentDamageSource() == null) return -Float.MAX_VALUE;
			if (!getRecentDamageSource().isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return -Float.MAX_VALUE;
		}
		return 0;
	}

}
