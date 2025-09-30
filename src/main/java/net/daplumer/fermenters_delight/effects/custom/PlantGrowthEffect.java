package net.daplumer.fermenters_delight.effects.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.Fertilizable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;

public class PlantGrowthEffect extends StatusEffect {
	public PlantGrowthEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		if( entity.getRandom().nextFloat() < 0.005F){
			BlockState state = world.getBlockState(entity.getBlockPos());
			if(state.isIn(BlockTags.BEE_GROWABLES) && state.getBlock() instanceof Fertilizable fertilizable){
				fertilizable.grow(world,entity.getRandom(), entity.getBlockPos(), state);
			}
			state = world.getBlockState(entity.getBlockPos().up());
			if(state.isIn(BlockTags.BEE_GROWABLES) && state.getBlock() instanceof Fertilizable fertilizable){
				fertilizable.grow(world,entity.getRandom(), entity.getBlockPos().up(), state);
			}
		}
		return true;
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return true;
	}
}
