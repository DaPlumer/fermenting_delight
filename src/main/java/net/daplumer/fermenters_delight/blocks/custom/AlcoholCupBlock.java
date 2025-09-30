package net.daplumer.fermenters_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.blocks.block_entities.AlcoholCupBlockEntity;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("DataFlowIssue")
public class AlcoholCupBlock extends Block implements BlockEntityProvider{
	public static final MapCodec<AlcoholCupBlock> CODEC = createCodec(AlcoholCupBlock::new);
	public static final Property<AlcoholCup> CUP_PROPERTY = EnumProperty.of("alcohol_cup_property", AlcoholCup.class);
	public static final Property<Direction> FACING = Properties.HORIZONTAL_FACING;

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(CUP_PROPERTY, FACING);
	}

	public AlcoholCupBlock(Settings settings) {
		super(settings);
	}

	@Override protected MapCodec<AlcoholCupBlock> getCodec() {return CODEC;}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return super.getPlacementState(ctx).with(FACING,ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		if(state.contains(CUP_PROPERTY) && state.contains(FACING)){
			return state.get(CUP_PROPERTY).getOutlineShape(state.get(FACING));
		}
		return super.getOutlineShape(state,world,pos,context);
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		ItemStack stack = super.getPickStack(world, pos, state, includeData);
		stack.applyComponentsFrom( world.getBlockEntity(pos, FermentersDelight.CUP_BLOCK_ENTITY_TYPE).orElseThrow().getComponents());
		stack.getItem().postProcessComponents(stack);
		return stack;
	}

	@Override
	public Item asItem() {return FermentersDelightItems.ALCOHOL_CUP;}

	@Override
	public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new AlcoholCupBlockEntity(pos,state);
	}

	@Override
	protected boolean canReplace(BlockState state, ItemPlacementContext context) {
		if (context.getStack().isOf(FermentersDelightItems.COCKTAIL_SHAKER)) return true;
		return super.canReplace(state, context);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if(player.isSneaking()){
			if (player.getMainHandStack().isEmpty()) {
				player.setStackInHand(Hand.MAIN_HAND, getPickStack(world, pos, world.getBlockState(pos), false));
				world.removeBlock(pos,false);
				return ActionResult.SUCCESS;
			}
		}
		return super.onUse(state, world, pos, player, hit);
	}

	@Override
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (stack.isOf(FermentersDelightItems.ALCOHOL_CUP) && stack.getCount() < stack.getMaxCount()){
			if(stack.get(FermentersDelightComponentTypes.CUP).equals(state.get(CUP_PROPERTY))) {
				stack.increment(1);
				world.removeBlock(pos, false);
				return ActionResult.SUCCESS;
			}
		}
		return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
	}

}
