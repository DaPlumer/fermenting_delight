package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.minecraft.item.ItemPlacementContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.common.block.RopeBlock;

@Mixin(RopeBlock.class)
public class RopeBlockMixin {
	@ModifyReturnValue(method = "canReplace", at = @At("RETURN"))
	boolean pepperPlanting(boolean original, @Local(argsOnly = true) ItemPlacementContext context){
		return original || context.getStack().isOf(BrewersDelightItems.CHILI_FLAKES);
	}
}
