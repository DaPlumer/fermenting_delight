package net.daplumer.brewers_delight;

import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholCupBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.screens.CocktailShakerScreen;
import net.daplumer.brewers_delight.blocks.screens.DistillerScreen;
import net.daplumer.brewers_delight.blocks.screens.KegScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class BrewersDelightClient implements ClientModInitializer {
    /**
     * Runs the mod initializer on the client environment.
     */
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ScreenHandlers.KEG_SCREEN, KegScreen::new);
        HandledScreens.register(ScreenHandlers.DISTILLER_SCREEN, DistillerScreen::new);
        HandledScreens.register(ScreenHandlers.COCKTAIL_SHAKER, CocktailShakerScreen::new);

        BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT, BrewersDelight.KEG, BrewersDelight.DISTILLER, BrewersDelight.ALCOHOL_CUP_BLOCK);
        EntityRendererRegistry.register(BrewersDelight.PESTILENCE_CLOUD, EmptyEntityRenderer::new);
        BlockEntityRendererFactories.register(BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE, AlcoholicDrinkBlockEntityRenderer::new);
        BlockEntityRendererFactories.register(BrewersDelight.CUP_BLOCK_ENTITY_TYPE, AlcoholCupBlockEntityRenderer::new);
    }
}
