package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Attackable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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

import java.util.Arrays;
import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements Attackable, ServerWaypoint {
	@Shadow
	public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> effect);

	@Shadow
	public abstract @Nullable DamageSource getRecentDamageSource();

	@Shadow private Optional<BlockPos> climbingPos;

	@Shadow private @Nullable DamageSource lastDamageSource;

	public LivingEntityMixin(EntityType<?> type, World world) {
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
	@ModifyExpressionValue(method = "isClimbing", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isIn(Lnet/minecraft/registry/tag/TagKey;)Z"))
	private boolean isClimbing(boolean original, @Local BlockPos blockPos, @Local BlockState blockState){
		return original
			|| (
				hasStatusEffect(ModStatusEffects.CLIMBING) &&
			Arrays.stream(Direction.values()).filter(it -> it.getHorizontalQuarterTurns() != -1).anyMatch(it -> !getWorld().getBlockState(blockPos.offset(it)).isAir())
				|! blockState.isAir()
			);
	}
	@ModifyReturnValue(method = "canGlide", at = @At("RETURN"))
	boolean canGlide(boolean original){
		return original &! hasStatusEffect(ModStatusEffects.HEAVY);
	}
	@ModifyReturnValue(method = "getHealth", at = @At("RETURN"))
	float healthModification(float o){
		return Math.max(o, (hasStatusEffect(ModStatusEffects.IMMORTAL) &! Optional.ofNullable(lastDamageSource).map(it -> it.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)).orElse(false))?.1F:0F);
	}

}
