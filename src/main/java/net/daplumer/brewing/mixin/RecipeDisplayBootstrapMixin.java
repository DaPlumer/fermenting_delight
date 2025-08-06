package net.daplumer.brewing.mixin;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.recipe.display.CiderPressRecipeDisplay;
import net.daplumer.brewing.recipe.display.CocktailRecipeDisplay;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.RecipeDisplayBootstrap;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeDisplayBootstrap.class)
public class RecipeDisplayBootstrapMixin {
    @Inject(method = "registerAndGetDefault", at = @At("HEAD"))
    private static void aVoid(Registry<RecipeDisplay.Serializer<?>> registry, CallbackInfoReturnable<RecipeDisplay.Serializer<?>> cir){
        Registry.register(registry, Identifier.of(Brewing.MOD_ID,"cocktails"), CocktailRecipeDisplay.SERIALIZER);
        Registry.register(registry, Identifier.of(Brewing.MOD_ID,"cider_press"), CiderPressRecipeDisplay.SERIALIZER);
    }
}
