package net.daplumer.fermenters_delight.mixin;

import net.minecraft.recipe.RecipePropertySet;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.registry.RegistryKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerRecipeManager.PropertySetBuilder.class)
public interface ServerRecipeManagerPropertySetBuilderInvoker {
	@Invoker("<init>")
	static ServerRecipeManager.PropertySetBuilder of(RegistryKey<RecipePropertySet> propertySetKey, ServerRecipeManager.SoleIngredientGetter ingredientGetter){
		throw new RuntimeException();
	}
}
