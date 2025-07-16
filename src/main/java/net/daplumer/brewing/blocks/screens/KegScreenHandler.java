package net.daplumer.brewing.blocks.screens;

import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.items.Mash;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class KegScreenHandler extends ScreenHandler {
    private PlayerInventory playerInventory;
    public final Slot barrelSlot;
    public KegScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory) {
        super(ScreenHandlers.KEG_SCREEN, syncId);
        addSlot(new Slot(inventory,0,75,35));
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
        if(playerStack.getItem() instanceof Mash && barrelSlot.getStack().isEmpty()){
            barrelSlot.setStack(playerStack);
            getSlot(slot).setStack(ItemStack.EMPTY);
            return playerStack;
        }
        return ItemStack.EMPTY;
    }


    /**
     * {@return whether the screen handler can be used}
     *
     * <p>Subclasses should call #canUse(ScreenHandlerContext, PlayerEntity, Block)}
     * or implement the check itself. The implementation should check that the
     * player is near the screen handler's source position (e.g. block position) and
     * that the source (e.g. block) is not destroyed.
     *
     * @param player
     */
    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }
}
