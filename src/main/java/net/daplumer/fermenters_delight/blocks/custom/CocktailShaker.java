package net.daplumer.fermenters_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.CocktailShakerBlockEntity;
import net.daplumer.fermenters_delight.blocks.screens.CocktailShakerScreenHandler;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

public class CocktailShaker extends Block implements BlockEntityProvider  {
    public static final MapCodec<CocktailShaker> CODEC = createCodec(CocktailShaker::new);
    public static final VoxelShape SHAPE = VoxelShapes.union(createColumnShape(4,0,11),createColumnShape(2,11,12));

    public CocktailShaker(Settings settings) {
        super(settings);
    }


    @Override
    public MapCodec<CocktailShaker> getCodec() {
        return CODEC;
    }

    @Override
    public Item asItem() {
        return FermentersDelightItems.COCKTAIL_SHAKER;
    }

    @Override
    protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getPickStack(world, pos, state, includeData);
        stack.applyComponentsFrom(world.getBlockEntity(pos,FermentersDelight.COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE).orElseThrow().createComponentMap());
        return stack;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if(player.isSneaking() && player.getMainHandStack().isEmpty()){
            player.setStackInHand(Hand.MAIN_HAND, getPickStack(world, pos, world.getBlockState(pos), false));
            world.removeBlock(pos,false);
            return ActionResult.SUCCESS;
        }
        if (!world.isClient) {
            player.openHandledScreen(state.createScreenHandlerFactory(world, pos));
        }

        return ActionResult.SUCCESS;
    }

    @Override
    protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world, BlockPos pos) {

            return new SimpleNamedScreenHandlerFactory(
                    (syncId, inventory, player) -> new CocktailShakerScreenHandler(syncId, inventory,world.getBlockEntity(pos, FermentersDelight.COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE).orElseThrow().inventory), Text.translatable("container.fermenters_delight.cocktail_shaker")
            );
    }
    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CocktailShakerBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
}
