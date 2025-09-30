package net.daplumer.fermenters_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.DistillerBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.AxisRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.DirectionTransformation;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("DataFlowIssue")
public class Distiller extends BlockWithEntity {
    public static final VoxelShape SHAPE = VoxelShapes.union(
            offset(9, 0, 5, 6),
            offset(11, 6, 7, 2, 6, 2),
            offset(10, 12, 6, 4),
            offset(1,0,5,6,7,6)
    );
    public static VoxelShape offset(int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ){
        return Block.createCuboidShape(minX, minY, minZ, minX + sizeX, minY + sizeY, minZ + sizeZ);
    }
    public static VoxelShape offset(int minX, int minY, int minZ, int size){
        return Block.createCuboidShape(minX, minY, minZ, minX + size, minY + size, minZ + size);
    }
    public static final MapCodec<Distiller> CODEC = createCodec(Distiller::new);

    public Distiller(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }
    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DistillerBlockEntity(pos,state);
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
            if(world.getBlockEntity(pos) instanceof DistillerBlockEntity distillerEntity){
                player.openHandledScreen(distillerEntity);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, FermentersDelight.DISTILLER_BLOCK_ENTITY_TYPE,((world1, pos, state1, blockEntity) -> blockEntity.tick(world1,pos,state1,blockEntity)));
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.transform(SHAPE, DirectionTransformation.fromRotations(AxisRotation.R0, AxisRotation.values()[state.get(Properties.HORIZONTAL_FACING).getHorizontalQuarterTurns()]));
    }

}
