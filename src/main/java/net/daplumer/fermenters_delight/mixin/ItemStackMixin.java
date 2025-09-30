package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.mashes.Mash;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStackMixin {
	@ModifyReturnValue(method = "areItemsEqual", at = @At("RETURN"))
	private static boolean isEqualMixin(boolean original, @Local(ordinal = 0, argsOnly = true) ItemStack stack1, @Local(ordinal = 1, argsOnly = true) ItemStack stack2){
		if(original){
			if(stack1.get(FermentersDelightComponentTypes.CONSUME_DATA) != stack2.get(FermentersDelightComponentTypes.CONSUME_DATA)) return false;
			if(stack1.get(FermentersDelightComponentTypes.CUP) != stack2.get(FermentersDelightComponentTypes.CUP)) return false;
			if(stack1.get(Mash.MASH_DATA) != stack2.get(Mash.MASH_DATA)) return false;
			return true;
		}
		return false;
	}
}
