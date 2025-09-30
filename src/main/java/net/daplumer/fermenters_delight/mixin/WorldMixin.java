package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.entity.EntityQueriable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.registry.ModBlocks;

@Mixin(World.class)
public abstract class WorldMixin{
	@Shadow public abstract boolean setBlockState(BlockPos pos, BlockState state);

	@Shadow public abstract BlockState getBlockState(BlockPos pos);

	@Inject(method = "breakBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z"), cancellable = true)
	void injected(BlockPos pos, boolean drop, Entity breakingEntity, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir, @Local(name ="blockState") BlockState state){
		if(state.isOf(FermentersDelightBlocks.PEPPER_PLANT) || state.isOf(FermentersDelightBlocks.PEPPER_PLANT_END)){
			if(breakingEntity instanceof PlayerEntity){
				cir.setReturnValue(setBlockState(pos, ModBlocks.ROPE.get().getDefaultState()));
				cir.cancel();
			}
		}

	}
	@Inject(method = "removeBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"), cancellable = true)
	void injected(BlockPos pos, boolean move, CallbackInfoReturnable<Boolean> cir){
		BlockState state = getBlockState(pos);
		if(state.isOf(FermentersDelightBlocks.PEPPER_PLANT) || state.isOf(FermentersDelightBlocks.PEPPER_PLANT_END)){
			cir.setReturnValue(setBlockState(pos, ModBlocks.ROPE.get().getDefaultState()));
			cir.cancel();
		}

	}
}
