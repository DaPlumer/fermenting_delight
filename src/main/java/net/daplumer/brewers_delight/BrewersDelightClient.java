package net.daplumer.brewers_delight;

import net.daplumer.brewers_delight.alcohol.effects.custom.GameCrashEffect;
import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholCupBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.screens.CocktailShakerScreen;
import net.daplumer.brewers_delight.blocks.screens.DistillerScreen;
import net.daplumer.brewers_delight.blocks.screens.KegScreen;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.entity.ai.brain.task.SleepTask;
import net.minecraft.server.world.SleepManager;
import vectorwing.farmersdelight.client.event.ClientSetupEvents;

import java.awt.*;

public class BrewersDelightClient implements ClientModInitializer {
    /**
     * Runs the mod initializer on the client environment.
     */
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ScreenHandlers.KEG_SCREEN, KegScreen::new);
        HandledScreens.register(ScreenHandlers.DISTILLER_SCREEN, DistillerScreen::new);
        HandledScreens.register(ScreenHandlers.COCKTAIL_SHAKER, CocktailShakerScreen::new);

        BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT, BrewersDelightBlocks.KEG, BrewersDelightBlocks.DISTILLER, BrewersDelightBlocks.ALCOHOL_CUP, BrewersDelightBlocks.PEPPER_PLANT, BrewersDelightBlocks.PEPPER_PLANT_END);
        EntityRendererRegistry.register(BrewersDelight.PESTILENCE_CLOUD, EmptyEntityRenderer::new);
        BlockEntityRendererFactories.register(BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE, AlcoholicDrinkBlockEntityRenderer::new);
        BlockEntityRendererFactories.register(BrewersDelight.CUP_BLOCK_ENTITY_TYPE, AlcoholCupBlockEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(GameCrashEffect.TrollPayload.ID, (ignored, context) ->{
            BrewersDelight.trolled = true;
            BrewersDelight.troll(null);
		});
    }
}
