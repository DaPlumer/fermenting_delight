package net.daplumer.brewers_delight.mixin;

import net.daplumer.brewers_delight.utils.ContainerHolder;
import net.minecraft.data.recipe.CraftingRecipeJsonBuilder;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

@Mixin(CookingPotRecipeBuilder.class)
public interface ContainerHolderMixin extends CraftingRecipeJsonBuilder {
 	@Accessor("container") ItemStack getContainer();
}
