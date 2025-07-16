package net.daplumer.brewing.blocks.screens;

import net.daplumer.brewing.alcohol.DistillationMethod;
import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.items.FermentedMash;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.*;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;
import org.jetbrains.annotations.Nullable;

public class DistillerScreenHandler extends ScreenHandler {
    public DistillerScreenHandler(int syncId, PlayerInventory inventory) {
        this(syncId, inventory, new SimpleInventory(3), new ArrayPropertyDelegate(2));
    }
    private final Inventory inventory;
    private PropertyDelegate propertyDelegate;



    public DistillerScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,PropertyDelegate propertyDelegate) {
        super(ScreenHandlers.DISTILLER_SCREEN, syncId);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;

        addSlot(new Slot(inventory,0,67 + DistillerScreen.XShift,48 + DistillerScreen.YShift){
            @Override public boolean canInsert(ItemStack stack) {return stack.getItem() instanceof FermentedMash fermentedMash && fermentedMash.getDistillationMethod() == DistillationMethod.EVAPORATION;}
        });

        addSlot(new Slot(inventory, 1,89 + DistillerScreen.XShift,48 + DistillerScreen.YShift){
            @Override public int getMaxItemCount() {return 1;}
            @Override public boolean canInsert(ItemStack stack) {return stack.isOf(Items.GLASS_BOTTLE);}
        });

        addSlot(new Slot(inventory,2,110 + DistillerScreen.XShift,48 + DistillerScreen.YShift){
            @Override public boolean canInsert(ItemStack stack) {return stack.isOf(Items.BLAZE_POWDER);}
        });

        addPlayerSlots(playerInventory,8,84);
        addProperties(propertyDelegate);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        ItemStack transferedItem = getSlot(slot).getStack();
        return switch (slot){
            case 0,1,2 -> {
                if (player.giveItemStack(transferedItem)) {
                    getSlot(slot).setStack(ItemStack.EMPTY);
                    yield transferedItem;
                }
                yield ItemStack.EMPTY;
            }
            default -> {
                if(transferedItem.isOf(Items.BLAZE_POWDER)) {
                    int itemsTransfered = Math.min(64 - getSlot(2).getStack().getCount(),transferedItem.getCount());
                    yield getSlot(2).insertStack(getSlot(slot).takeStack(itemsTransfered));
                }
                if(transferedItem.isOf(Items.GLASS_BOTTLE)) yield getSlot(1).hasStack()?ItemStack.EMPTY:getSlot(1).insertStack(getSlot(slot).takeStack(1));
                if(transferedItem.getItem() instanceof FermentedMash fermentedMash) yield (fermentedMash.getDistillationMethod() != DistillationMethod.EVAPORATION || getSlot(0).hasStack())?ItemStack.EMPTY: getSlot(0).insertStack(getSlot(slot).takeStack(1));

                yield ItemStack.EMPTY;
            }
        };
    }
    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }
    public int getProgress(){
        return propertyDelegate.get(0);
    }
    public int getFuel(){
        return propertyDelegate.get(1);
    }

}
