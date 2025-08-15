package net.daplumer.brewers_delight.mixin;

import net.minecraft.client.gui.screen.recipebook.GhostRecipe;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.context.ContextParameterMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GhostRecipe.class)
public interface GhostRecipeInvoker {
    @Invoker("addItems")
    void addItemsInvoker(Slot slot, ContextParameterMap context, SlotDisplay display, boolean resultSlot);
    @Invoker("addInputs")
    void addInputsInvoker(Slot slot, ContextParameterMap context, SlotDisplay display);
    @Invoker("addResults")
    void addResultsInvoker(Slot slot, ContextParameterMap context, SlotDisplay display);
}
