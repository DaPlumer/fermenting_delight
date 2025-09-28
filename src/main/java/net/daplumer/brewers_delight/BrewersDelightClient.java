package net.daplumer.brewers_delight;

import net.daplumer.brewers_delight.alcohol.effects.custom.GameCrashEffect;
import net.daplumer.brewers_delight.alcohol.effects.custom.TrollEffect;
import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholCupBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntityRenderer;
import net.daplumer.brewers_delight.blocks.screens.CocktailShakerScreen;
import net.daplumer.brewers_delight.blocks.screens.DistillerScreen;
import net.daplumer.brewers_delight.blocks.screens.KegScreen;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.impl.screenhandler.Networking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.awt.*;
import java.net.URI;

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
        ClientPlayNetworking.registerGlobalReceiver(TrollEffect.TrollPayload.ID, (it, ignored) ->{
            MinecraftClient.getInstance().player.sendMessage(Text.literal("You like kissing boys don't you? :3"), true);
            Util.getOperatingSystem().open(URI.create("https://youtu.be/J9La5ErKGss"));}
        );
    }
}
