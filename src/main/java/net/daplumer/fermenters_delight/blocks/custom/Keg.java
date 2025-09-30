package net.daplumer.fermenters_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.KegBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.DirectionTransformation;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class Keg extends BlockWithEntity {
    public static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidZShape(12,4,16,0,16),
            Block.createCuboidShape(2,0,0,3,4,16),
            Block.createCuboidShape(13,0,0,14,4,16)
    );
    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(Properties.HORIZONTAL_FACING);
    }

    public static final MapCodec<Keg> CODEC = createCodec(Keg::new);
    public Keg(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }
    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new KegBlockEntity(pos,state);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(Properties.HORIZONTAL_FACING, Direction.NORTH).getAxis() == Direction.Axis.Z?SHAPE: VoxelShapes.transform(SHAPE, DirectionTransformation.ROT_90_Y_POS);
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        return super.getPlacementState(ctx).with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing());
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if(!world.isClient){
            if(world.getBlockEntity(pos) instanceof KegBlockEntity kegEntity){
                player.openHandledScreen(kegEntity);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        super.randomTick(state, world, pos, random);
        KegBlockEntity blockEntity = world.getBlockEntity(pos, FermentersDelight.KEG_BLOCK_ENTITY_TYPE).orElseThrow();
        blockEntity.randomTick(world);
    }

}
