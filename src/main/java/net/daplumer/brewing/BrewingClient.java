package net.daplumer.brewing;

import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.blocks.screens.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class BrewingClient implements ClientModInitializer {
    /**
     * Runs the mod initializer on the client environment.
     */
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ScreenHandlers.KEG_SCREEN, KegScreen::new);
        HandledScreens.register(ScreenHandlers.DISTILLER_SCREEN, DistillerScreen::new);
        HandledScreens.register(ScreenHandlers.COCKTAIL_SHAKER, CocktailShakerScreen::new);

        BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT,Brewing.KEG, Brewing.DISTILLER);
        EntityRendererRegistry.register(Brewing.PESTILENCE_CLOUD, EmptyEntityRenderer::new);
    }
}
