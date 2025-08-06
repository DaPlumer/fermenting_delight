package net.daplumer.brewing.blocks;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.block_entities.CiderPressBlockEntity;
import net.daplumer.brewing.blocks.block_entities.DistillerBlockEntity;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.DirectionTransformation;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class CiderPress extends BlockWithEntity {
	public static final MapCodec<CiderPress> CODEC = createCodec(CiderPress::new);

	public CiderPress(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	/**
	 * {@return a new block entity instance}
	 *
	 * <p>For example:
	 * <pre>{@code
	 * @Override
	 * public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
	 *   return new MyBlockEntity(pos, state);
	 * }
	 * }</pre>
	 *
	 * @param pos
	 * @param state
	 * @implNote While this is marked as nullable, in practice this should never return
	 * {@code null}. {@link PistonExtensionBlock} is the only block in vanilla that
	 * returns {@code null} inside the implementation.
	 */
	@Override
	public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new CiderPressBlockEntity(pos,state);
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return super.getPlacementState(ctx).with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing());
	}
	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(Properties.HORIZONTAL_FACING);
	}
	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if(!world.isClient){
			if(world.getBlockEntity(pos) instanceof CiderPressBlockEntity blockEntity){
				player.openHandledScreen(blockEntity);
			}
		}
		return ActionResult.SUCCESS;
	}

	//@Override
	//public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
	//	return validateTicker(type, Brewing.CIDER_PRESS_BLOCK_ENTITY_TYPE,((world1, pos, state1, blockEntity) -> blockEntity.tick(world1,pos,state1,blockEntity)));
	//}
}
