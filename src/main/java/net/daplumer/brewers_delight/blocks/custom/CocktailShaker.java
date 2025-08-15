package net.daplumer.brewers_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.blocks.screens.CocktailShakerScreenHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CocktailShaker extends Block {
    public static final MapCodec<CocktailShaker> CODEC = createCodec(CocktailShaker::new);


    @Override
    public MapCodec<CocktailShaker> getCodec() {
        return CODEC;
    }
    public CocktailShaker(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            player.openHandledScreen(state.createScreenHandlerFactory(world, pos));
        }

        return ActionResult.SUCCESS;
    }

    @Override
    protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world, BlockPos pos) {
        return new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, player) -> new CocktailShakerScreenHandler(syncId, inventory, ScreenHandlerContext.create(world, pos)), Text.translatable("container.brewers_delight.cocktail_shaker")
        );
    }
}
