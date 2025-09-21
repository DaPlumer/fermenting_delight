package net.daplumer.brewers_delight.blocks.pepper;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public class PepperPlant extends AbstractPlantBlock {
	public static final MapCodec<PepperPlant> CODEC = createCodec(PepperPlant::new);
	public static final Property<Integer> GROWTH = Properties.AGE_3;
	public static final VoxelShape SHAPE = Block.createColumnShape(8, 0, 16);

	public PepperPlant(Settings settings) {
		super(settings, Direction.DOWN, SHAPE, false);
	}

	@Override
	protected MapCodec<? extends PepperPlant> getCodec() {
		return CODEC;
	}

	@Override
	protected AbstractPlantStemBlock getStem() {
		return BrewersDelightBlocks.PEPPER_PLANT_END;
	}

	@Override
	public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state) {
		return !isGrown(state);
	}

	@Override
	public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
		return !isGrown(state);
	}

	@Override
	public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
		world.setBlockState(pos, state.with(GROWTH, Math.min(getGrowth(state) + random.nextBetween(1,2), 3)), Block.NOTIFY_LISTENERS);
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(GROWTH);
	}

	public static int getGrowth(BlockState state){
		return state.get(GROWTH);
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		return BrewersDelightItems.CHILI_FLAKES.getDefaultStack();
	}
	public static boolean isGrown(BlockState state){
		return getGrowth(state) == 3;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {

		if (isGrown(state)) {
			Block.dropStack(world, pos, new ItemStack(BrewersDelightItems.CHILI_PEPPER, 3));
			float f = MathHelper.nextBetween(world.random, 0.8F, 1.2F);
			world.playSound(null, pos, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES, SoundCategory.BLOCKS, 1.0F, f);
			BlockState blockState = state.with(GROWTH, 0);
			world.setBlockState(pos, blockState, Block.NOTIFY_LISTENERS);
			world.emitGameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Emitter.of(player, blockState));
			return ActionResult.SUCCESS;
		} else {
			return ActionResult.PASS;
		}
	}
	@Override
	protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (!state.canPlaceAt(world, pos)) {
			world.breakBlock(pos, true);
			world.setBlockState(pos, ModBlocks.ROPE.get().getDefaultState(),Block.NOTIFY_ALL_AND_REDRAW);
		}
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if(random.nextInt(10) == 5) world.setBlockState(pos, state.with(GROWTH, Math.min(getGrowth(state) + 1, 3)), Block.NOTIFY_LISTENERS);
	}

	@Override
	protected boolean hasRandomTicks(BlockState state) {
		return true;
	}
}
