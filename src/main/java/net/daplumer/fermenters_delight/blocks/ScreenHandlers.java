package net.daplumer.fermenters_delight.blocks;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.screens.CocktailShakerScreenHandler;
import net.daplumer.fermenters_delight.blocks.screens.DistillerScreenHandler;
import net.daplumer.fermenters_delight.blocks.screens.KegScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ScreenHandlers {
    public static void initialize(){}
    public static final ScreenHandlerType<KegScreenHandler> KEG_SCREEN = register("keg", KegScreenHandler::new);
    public static final ScreenHandlerType<DistillerScreenHandler> DISTILLER_SCREEN = register("distiller", DistillerScreenHandler::new);
    public static final ScreenHandlerType<CocktailShakerScreenHandler> COCKTAIL_SHAKER = register("cocktail_shaker", CocktailShakerScreenHandler::new);
    public static <T extends ScreenHandler> ScreenHandlerType<T> register(String name, ScreenHandlerType.Factory<T> factory){
        return Registry.register(Registries.SCREEN_HANDLER,Identifier.of(FermentersDelight.MOD_ID,name), new ScreenHandlerType<T>(factory, FeatureFlags.VANILLA_FEATURES));
    }
}
