package net.daplumer.brewers_delight.blocks.pepper;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.block.AbstractPlantStemBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.WorldView;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModItems;

public class PepperPlantEnd extends AbstractPlantStemBlock {
	public static final MapCodec<PepperPlantEnd> CODEC = createCodec(PepperPlantEnd::new);
	public static final VoxelShape SHAPE = VoxelShapes.union(
		createColumnShape(8, 11, 16),
		createColumnShape(2, 0, 16)
	);
	public PepperPlantEnd(Settings settings) {
		super(settings, Direction.DOWN, SHAPE, false, 0.7);
	}

	@Override
	protected MapCodec<? extends PepperPlantEnd> getCodec() {
		return CODEC;
	}

	@Override
	protected Block getPlant() {
		return BrewersDelightBlocks.PEPPER_PLANT;
	}

	@Override
	protected int getGrowthLength(Random random) {
		return 1;
	}

	@Override
	protected boolean chooseStemState(BlockState state) {
		return state.isOf(ModBlocks.ROPE.get());
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		return BrewersDelightItems.CHILI_FLAKES.getDefaultStack();
	}
	@Override
	protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (!state.canPlaceAt(world, pos)) {
			world.breakBlock(pos, true);
			world.setBlockState(pos, ModBlocks.ROPE.get().getDefaultState(),Block.NOTIFY_ALL_AND_REDRAW);
		}
	}

	@Override
	protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		BlockPos blockPos = pos.offset(this.growthDirection.getOpposite());
		BlockState blockState = world.getBlockState(blockPos);
		return !this.canAttachTo(blockState)
			? false
			: blockState.isOf(this.getStem()) || blockState.isOf(this.getPlant()) ||((state.isOf(this.getStem()) || state.isOf(this.getPlant()) || state.isOf(ModBlocks.ROPE.get())) && blockState.isSideSolidFullSquare(world, blockPos, this.growthDirection));
	}

	@Override
	public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
		BlockPos blockPos = pos.offset(this.growthDirection);
		int i = Math.min(state.get(AGE) + 1, 25);

		world.setBlockState(blockPos, state.with(AGE, i));
		world.setBlockState(pos, getPlant().getDefaultState());
	}
}
