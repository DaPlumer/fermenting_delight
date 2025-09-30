package net.daplumer.fermenters_delight.mixin;

import net.minecraft.data.recipe.CraftingRecipeJsonBuilder;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

@Mixin(CookingPotRecipeBuilder.class)
public interface CookingPotRecipeBuilderMixin extends CraftingRecipeJsonBuilder {
 	@Accessor("container") ItemStack getContainer();
}
