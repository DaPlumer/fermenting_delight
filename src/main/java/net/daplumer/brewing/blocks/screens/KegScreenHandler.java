package net.daplumer.brewing.blocks.screens;

import net.daplumer.brewing.blocks.Keg;
import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.items.Mash;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class KegScreenHandler extends ScreenHandler {
    private PlayerInventory playerInventory;
    public final Slot barrelSlot;
    public KegScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory) {
        super(ScreenHandlers.KEG_SCREEN, syncId);
        addSlot(new Slot(inventory,0,75,35){
                    @Override
                    public boolean canInsert(ItemStack stack) {
                        return true;
                    }

                    @Override
                    public int getMaxItemCount() {
                        return 1;
                    }
                }
        );
        barrelSlot = getSlot(0);
        addPlayerSlots(playerInventory,8,84);
        addProperties(new ArrayPropertyDelegate(2));
        this.playerInventory = playerInventory;
    }
    public KegScreenHandler(int syncId, PlayerInventory inventory){
        this(syncId, inventory, new SimpleInventory(1));
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        if(slot == 0){ // take from barrel
            ItemStack ogStack = barrelSlot.getStack();
            if(player.giveItemStack(ogStack)) barrelSlot.setStack(ItemStack.EMPTY);
            return ogStack;
        }

        ItemStack playerStack = getSlot(slot).getStack();
        if(Keg.RECIPIE_MAP.containsKey(playerStack.getItem()) && barrelSlot.getStack().isEmpty()){
            barrelSlot.setStack(playerStack.copyWithCount(1));
            getSlot(slot).takeStack(1);
            return playerStack.copyWithCount(1);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }
}
