package net.daplumer.brewers_delight.mixin;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookProvider;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.client.gui.CookingPotScreen;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

@Mixin(CookingPotScreen.class)
public abstract class CookingPotScreenMixin extends RecipeBookScreen<CookingPotMenu> implements RecipeBookProvider {
	public CookingPotScreenMixin(CookingPotMenu handler, RecipeBookWidget<?> recipeBook, PlayerInventory inventory, Text title) {
		super(handler, recipeBook, inventory, title);
	}
	@Redirect(method = "renderMealDisplayTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/text/Text;translatable(Ljava/lang/String;)Lnet/minecraft/text/MutableText;", ordinal = 0))
	MutableText getKey(String key){
		return (handler.getSlot(6).getStack().get(DataComponentTypes.ITEM_NAME).copy());
	}
	@ModifyArg(method = "renderMealDisplayTooltip", at = @At(value = "INVOKE", target = "Lvectorwing/farmersdelight/common/utility/TextUtils;getTranslation(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/text/MutableText;", ordinal = 0),index = 1)
	Object[] getContainer(Object[] args){
		if(handler.blockEntity.getContainer().isOf(BrewersDelight.getCupItem())){
			return new Text[]{Text.translatable(handler.blockEntity.getContainer().get(BrewersDelightComponentTypes.CUP).getModelId().toTranslationKey("item"))};
		}
		return args;
	}
}
