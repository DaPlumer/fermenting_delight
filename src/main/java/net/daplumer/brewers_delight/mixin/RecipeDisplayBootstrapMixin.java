package net.daplumer.brewers_delight.mixin;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.recipe.display.CocktailRecipeDisplay;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.RecipeDisplayBootstrap;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeDisplayBootstrap.class)
public abstract class RecipeDisplayBootstrapMixin {
    @Inject(method = "registerAndGetDefault", at = @At("HEAD"))
    private static void aVoid(Registry<RecipeDisplay.Serializer<?>> registry, CallbackInfoReturnable<RecipeDisplay.Serializer<?>> cir){
        Registry.register(registry, Identifier.of(BrewersDelight.MOD_ID,"cocktails"), CocktailRecipeDisplay.SERIALIZER);
    }
}
