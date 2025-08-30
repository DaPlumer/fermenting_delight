package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes;
import net.daplumer.brewers_delight.mashes.Mash;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStackMixin {
	@ModifyReturnValue(method = "areItemsEqual", at = @At("RETURN"))
	private static boolean isEqualMixin(boolean original, @Local(ordinal = 0, argsOnly = true) ItemStack stack1, @Local(ordinal = 1, argsOnly = true) ItemStack stack2){
		if(original){
			if(stack1.get(BrewersDelightComponentTypes.CONSUME_DATA) != stack2.get(BrewersDelightComponentTypes.CONSUME_DATA)) return false;
			if(stack1.get(BrewersDelightComponentTypes.CUP) != stack2.get(BrewersDelightComponentTypes.CUP)) return false;
			if(stack1.get(Mash.MASH_DATA) != stack2.get(Mash.MASH_DATA)) return false;
			return true;
		}
		return false;
	}
}
