package net.daplumer.brewers_delight.blocks.screens;

import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.recipe.ModRecipePropertySets;
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

import static net.daplumer.brewers_delight.blocks.screens.DistillerScreen.XShift;
import static net.daplumer.brewers_delight.blocks.screens.DistillerScreen.YShift;

public class DistillerScreenHandler extends ScreenHandler {
    public DistillerScreenHandler(int syncId, PlayerInventory inventory) {
        this(syncId, inventory, new SimpleInventory(6), new ArrayPropertyDelegate(3));
    }
    private final Inventory inventory;
    private PropertyDelegate propertyDelegate;
    DistillerRecipe currentRecipe;

    protected static boolean canMerge(ItemStack a, ItemStack b){
        if(a.isEmpty() || b.isEmpty()) return true;
        return (a.getCount() + b.getCount() <= a.getMaxCount() && ItemStack.areItemsAndComponentsEqual(a.copyWithCount(1), b.copyWithCount(1)) && a.isStackable());
    }



    public DistillerScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,PropertyDelegate propertyDelegate) {
        super(ScreenHandlers.DISTILLER_SCREEN, syncId);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;
        addSlot(new Slot(inventory, 0,100 + XShift,45 + YShift){
            @Override public boolean canInsert(ItemStack stack) {return false;}
        });

        addSlot(new Slot(inventory, 1,69 + XShift,9 + YShift){
            @Override public int getMaxItemCount() {return 16;}
            @Override public boolean canInsert(ItemStack stack) {return false;}

            @Override
            public boolean canTakeItems(PlayerEntity playerEntity) {return false;}
        });

        addSlot(new Slot(inventory,2,36 + XShift,48 + YShift){
            @Override public boolean canInsert(ItemStack stack) {return stack.isOf(Items.BLAZE_POWDER);}
        });
        addSlot(new Slot(inventory,3,71 + XShift,45 + YShift){
            @Override public boolean canInsert(ItemStack stack) {
                return playerInventory.player.getWorld().getRecipeManager().getPropertySet(ModRecipePropertySets.DISTILLING).canUse(stack);
            }
        });

        addSlot(new Slot(inventory, 4,92 + XShift, 67 + YShift){
            @Override
            public boolean canInsert(ItemStack stack) {
                return playerInventory.player.getWorld().getRecipeManager().getPropertySet(ModRecipePropertySets.DISTILLING_CONTAINER).canUse(stack);
            }
        });
        addSlot(new Slot(inventory, 5, 71 + XShift, 74 + YShift){
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }
        });

        addPlayerSlots(playerInventory,7,99);
        addProperties(propertyDelegate);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2.hasStack()) {
            ItemStack itemStack2 = slot2.getStack();
            itemStack = itemStack2.copy();
            if (slot == 0) {
                itemStack2.getItem().onCraftByPlayer(itemStack2, player);
                if (!this.insertItem(itemStack2, 9, 41, true)) {
                    return ItemStack.EMPTY;
                }

                slot2.onQuickTransfer(itemStack2, itemStack);
            } else if (slot >= 5 && slot < 41) {
                if (!this.insertItem(itemStack2, 2, 5, false)) {
                    if (slot < 34) {
                        if (!this.insertItem(itemStack2, 34, 41, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.insertItem(itemStack2, 9, 34, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.insertItem(itemStack2, 9, 41, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot2.setStack(ItemStack.EMPTY);
            } else {
                slot2.markDirty();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot2.onTakeItem(player, itemStack2);
            if (slot == 0) {
                player.dropItem(itemStack2, false);
            }
        }

        return itemStack;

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
    public int getRecipeTime(){
        return propertyDelegate.get(2);
    }

}
