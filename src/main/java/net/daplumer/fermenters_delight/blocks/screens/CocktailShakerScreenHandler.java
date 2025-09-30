package net.daplumer.fermenters_delight.blocks.screens;

import net.daplumer.fermenters_delight.blocks.ScreenHandlers;
import net.daplumer.fermenters_delight.cocktail_shaker.CocktailShakerInventory;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.daplumer.fermenters_delight.recipe.ModRecipePropertySets;
import net.daplumer.fermenters_delight.recipe.clone.InputSlotFillerClone;
import net.daplumer.fermenters_delight.recipe.clone.RecipeFinderClone;
import net.daplumer.fermenters_delight.recipe.custom.CocktailRecipe;
import net.daplumer.fermenters_delight.recipe.custom.CocktailRecipeInput;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.book.RecipeBookType;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;

import java.util.List;

public class CocktailShakerScreenHandler extends AbstractRecipeScreenHandler {
    private final CocktailShakerInventory blockInventory;
    private final PlayerInventory playerInventory;
    public CocktailShakerScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId,playerInventory, new CocktailShakerInventory());
    }
    public CocktailShakerScreenHandler(int syncId, PlayerInventory playerInventory, CocktailShakerInventory blockInventory){
        super(ScreenHandlers.COCKTAIL_SHAKER, syncId);
        this.playerInventory = playerInventory;
        this.blockInventory = blockInventory;
        addSlot(new ToppingSlot(0,71,31));
        addSlot(new ToppingSlot(1, 89, 31));
        for (int Yshift = 0; Yshift < 3; Yshift ++ ){
            addSlot(new DrinkSlot(Yshift*2 + 2, 71, 52 + 18*Yshift));
            addSlot(new DrinkSlot(Yshift*2 + 3, 89, 52 + 18*Yshift));
        }
        addPlayerSlots(playerInventory,8,116);

    }


    @Override
    public PostFillAction fillInputSlots(boolean craftAll, boolean creative, RecipeEntry<?> recipe, ServerWorld world, PlayerInventory inventory) {
        List<Slot> inputSlots = slots.subList(0, 8);
        return InputSlotFillerClone.fill(new InputSlotFillerClone.HandlerClone<>() {
            @Override
            public void populateRecipeFinder(RecipeFinderClone finder) {
                blockInventory.forEachInput(finder::addInputIfUsable);
                playerInventory.getMainStacks().forEach(finder::addInputIfUsable);
            }

            @Override
            public void clear() {
                blockInventory.clear();
            }

            @Override
            public boolean matches(RecipeEntry<CocktailRecipe> entry) {
                return entry.value().matches(CocktailRecipeInput.of(blockInventory.getToppings(), blockInventory.getDrinks()), world);
            }
        }, 2, 4, inputSlots, inputSlots, inventory, (RecipeEntry<CocktailRecipe>)recipe, craftAll, creative);
    }


    @Override
    public void populateRecipeFinder(RecipeFinder finder) {
        this.blockInventory.provideRecipeInputs(finder);
    }
    public RecipeFinderClone createRecipeFinderClone(){
        RecipeFinderClone clone = new RecipeFinderClone();
        playerInventory.getMainStacks().forEach(clone::addInputIfUsable);
        blockInventory.forEachInput(clone::addInputIfUsable);
        return clone;
    }

    @Override
    public RecipeBookType getCategory() {
        return RecipeBookType.CRAFTING;
    }



    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2.hasStack()) {
            ItemStack itemStack2 = slot2.getStack();
            itemStack = itemStack2.copy();
            if (slot <= 8) {
                if (!this.insertItem(itemStack2, 8, 44, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.insertItem(itemStack2, 0, 8, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot2.setStackNoCallbacks(ItemStack.EMPTY);
            } else {
                slot2.markDirty();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot2.onTakeItem(player, itemStack2);
        }

        return itemStack;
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

    public class ToppingSlot extends Slot {
        public ToppingSlot(int index, int x, int y) {
            super(blockInventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return CocktailShakerScreenHandler.this.playerInventory.player.getWorld().getRecipeManager().getPropertySet(ModRecipePropertySets.COCKTAIL_SHAKER_TOPPINGS).canUse(stack);
        }
    }
    public class DrinkSlot extends Slot {
        public DrinkSlot(int index, int x, int y) {
            super(blockInventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return super.canInsert(stack) && stack.isIn(ConventionalItemTags.DRINKS) &! stack.isOf(Items.BUNDLE) &! stack.isIn(ItemTags.SHULKER_BOXES) &! stack.isOf(FermentersDelightItems.COCKTAIL_SHAKER);
        }
    }
}