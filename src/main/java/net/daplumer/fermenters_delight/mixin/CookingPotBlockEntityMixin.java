package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.refabricated.inventory.ItemStackHandler;

import static vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.MEAL_DISPLAY_SLOT;
import static vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.OUTPUT_SLOT;

@Mixin(CookingPotBlockEntity.class)
public abstract class CookingPotBlockEntityMixin {
	@Shadow @Final private ItemStackHandler inventory;
	@Inject(method = "useStoredContainersOnMeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;decrement(I)V", ordinal = 1), cancellable = true)
	void aVoid(CallbackInfo ci, @Local(ordinal = 0) int mealCount){
		ItemStack mealStack = inventory.getStackInSlot(MEAL_DISPLAY_SLOT);
		ItemStack outputStack = inventory.getStackInSlot(OUTPUT_SLOT);
		if(!outputStack.isEmpty()){
			if(!ItemStack.areItemsEqual(outputStack, mealStack)){
				ci.cancel();
			}
		}
	}
}
