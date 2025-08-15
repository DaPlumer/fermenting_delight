package net.daplumer.brewers_delight.blocks.screens;

import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipeInput;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.recipe.InputSlotFiller;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.book.RecipeBookType;
import net.minecraft.screen.AbstractCraftingScreenHandler;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CocktailShakerScreenHandler extends AbstractCraftingScreenHandler {
    private final ScreenHandlerContext context;
    private final PlayerEntity player;


    public CocktailShakerScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
    }
    public CocktailShakerScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context){
        super(ScreenHandlers.COCKTAIL_SHAKER, syncId, 2, 4);
        this.context = context;
        this.player = playerInventory.player;
        addSlot(new CraftingResultSlot(player, craftingInventory, craftingResultInventory, 0, 35, 11){
                    @Override
                    public void onTakeItem(PlayerEntity player, ItemStack stack) {
                        onCrafted(stack);
                        Item spareStack = getStack().getRecipeRemainder().getItem();
                        boolean hasTakenBottle = false;
                        for(int i = 1; i < 3; i++){
                            slots.get(i).takeStack(1);
                        }
                        for (int i = 3; i < 9; i++){
                            Slot slot = slots.get(i);
                            if((slot.hasStack()) &! hasTakenBottle){
                                hasTakenBottle = true;
                                slot.setStack(ItemStack.EMPTY);
                            }else {
                                slot.setStack(slot.getStack().getRecipeRemainder());
                            }
                        }
                    }
                }
        );
        addInputSlots(25,36);
        addResultSlot(player,35, 11);
        addPlayerSlots(playerInventory,8, 134);
    }

    protected void addInputSlots(int x, int y) {
        int width = getWidth();
        int height = getHeight();
        for (int j = 0; j < width; j++) {
            this.addSlot(new ToppingsSlot(this.craftingInventory, j, x + j * 20, y + 0 * 22));
        }
        for (int i = 1; i < height; i++) {
            for (int j = 0; j < width; j++) {
                this.addSlot(new DrinkSlot(this.craftingInventory, j + i * width, x + j * 20, y + i * 22));
            }
        }
    }
    protected class ToppingsSlot extends Slot{
        public ToppingsSlot(Inventory inventory, int index, int x, int y) {super(inventory, index, x, y);}
        @Override public boolean canInsert(ItemStack stack) {return !stack.isIn(ConventionalItemTags.DRINKS);}

        @Override
        public void onTakeItem(PlayerEntity player, ItemStack stack) {
            super.onTakeItem(player, stack);
            if(stack.getCount() < getStack().getCount()) return;
            if(player.getWorld() instanceof ServerWorld serverWorld) updateResult(serverWorld,player,null);
        }
    }
    protected final class DrinkSlot extends Slot{
        public DrinkSlot(Inventory inventory, int index, int x, int y) {super(inventory, index, x, y);}
        @Override public int getMaxItemCount() {return 1;}
        @Override public boolean canInsert(ItemStack stack) {return stack.isIn(ConventionalItemTags.DRINKS);}

        @Override
        public void onTakeItem(PlayerEntity player, ItemStack stack) {
            super.onTakeItem(player, stack);
            if(player.getWorld() instanceof ServerWorld serverWorld) updateResult(serverWorld,player,null);
        }
    }

    @Override
    public Slot getOutputSlot() {
        return getSlot(0);
    }

    @Override
    public List<Slot> getInputSlots() {
        return slots.subList(1,9);
    }

    @Override
    protected PlayerEntity getPlayer() {
        return player;
    }

    @Override
    public RecipeBookType getCategory() {
        return RecipeBookType.CRAFTING;
    }

    /**
     * Quick-moves the stack at {@code slot} to other
     * slots of the screen handler that belong to a different inventory or
     * another section of the same inventory. For example, items can be quick-moved
     * between a chest's slots and the player inventory or between the main player inventory
     * and the hotbar.
     *
     * <p>Subclasses should call {@link #insertItem}, and if the insertion was successful,
     * clear the slot (if the stack is exhausted) or mark it as dirty. See the vanilla
     * subclasses for basic implementation.
     *
     * <p>Quick-moving is also known as "shift-clicking" since it's usually triggered
     * using <kbd>Shift</kbd>+<kbd>left click</kbd>.
     *
     * @param player
     * @param slot   the index of the slot to quick-move from
     * @return {@link ItemStack#EMPTY} when no stack can be transferred, otherwise
     * the original stack
     * @see #insertItem
     */
    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2 != null && slot2.hasStack()) {
            ItemStack itemStack2 = slot2.getStack();
            itemStack = itemStack2.copy();
            if (slot == 0) {
                itemStack2.getItem().onCraftByPlayer(itemStack2, player);
                if (!this.insertItem(itemStack2, 9, 43, true)) {
                    return ItemStack.EMPTY;
                }

                slot2.onQuickTransfer(itemStack2, itemStack);
            } else if (slot >= 9 && slot < 43) {
                if (!this.insertItem(itemStack2, 1, 9, false)) {
                    if (slot < 34) {
                        if (!this.insertItem(itemStack2, 34, 43, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.insertItem(itemStack2, 9, 34, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.insertItem(itemStack2, 9, 43, false)) {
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

    /**
     * {@return whether the screen handler can be used}
     *
     * <p>Subclasses should call #canUse(ScreenHandlerContext, PlayerEntity, Block)}
     * or implement the check itself. The implementation should check that the
     * player is near the screen handler's source position (e.g. block position) and
     * that the source (e.g. block) is predicate destroyed.
     *
     * @param player
     */
    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    protected void updateResult(
            ServerWorld world,
            PlayerEntity player,
            @Nullable RecipeEntry<CocktailRecipe> recipe
    ) {
        CocktailRecipeInput craftingRecipeInput = CocktailRecipeInput.of(getInputSlots().stream().map(Slot::getStack).toList());
        ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)player;
        ItemStack itemStack = ItemStack.EMPTY;
        Optional<RecipeEntry<CocktailRecipe>> optional = world.getServer().getRecipeManager().getFirstMatch(ModRecipeTypes.COCKTAIL_STIRRING, craftingRecipeInput, world, recipe);
        if (optional.isPresent()) {
            RecipeEntry<CocktailRecipe> recipeEntry = optional.get();
            CocktailRecipe craftingRecipe = recipeEntry.value();
            if (craftingResultInventory.shouldCraftRecipe(serverPlayerEntity, recipeEntry)) {
                ItemStack itemStack2 = craftingRecipe.craft(craftingRecipeInput, world.getRegistryManager());
                if (itemStack2.isItemEnabled(world.getEnabledFeatures())) {
                    itemStack = itemStack2;
                }
            }
        }

        craftingResultInventory.setStack(0, itemStack);
        setReceivedStack(0, itemStack);
        serverPlayerEntity.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(syncId, nextRevision(), 0, itemStack));
    }

    @Override
    public void onContentChanged(@Nullable Inventory inventory) {
            this.context.run((world, pos) -> {
                if (world instanceof ServerWorld serverWorld) {
                    updateResult( serverWorld, this.player, null);
                }
            });
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.context.run((world, pos) -> this.dropInventory(player, this.craftingInventory));
    }

    @Override
    public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
        return slot.inventory != this.craftingResultInventory && super.canInsertIntoSlot(stack, slot);
    }

    @Override
    public PostFillAction fillInputSlots(boolean craftAll, boolean creative, RecipeEntry<?> recipe, ServerWorld world, PlayerInventory inventory)  {
        RecipeEntry<CocktailRecipe> recipeEntry = (RecipeEntry<CocktailRecipe>)recipe;
        this.onInputSlotFillStart();

        AbstractRecipeScreenHandler.PostFillAction var8;
        try {
            List<Slot> list = this.getInputSlots();
            var8 = InputSlotFiller.fill(
                    new InputSlotFiller.Handler<CocktailRecipe>() {
                        @Override
                        public void populateRecipeFinder(RecipeFinder finder) {
                            CocktailShakerScreenHandler.this.populateRecipeFinder(finder);
                        }

                        @Override
                        public void clear() {
                            CocktailShakerScreenHandler.this.craftingResultInventory.clear();
                            CocktailShakerScreenHandler.this.craftingInventory.clear();
                        }

                        @Override
                        public boolean matches(RecipeEntry<CocktailRecipe> entry) {
                            return entry.value()
                                    .matches(CocktailRecipeInput.of( CocktailShakerScreenHandler.this.craftingInventory.getHeldStacks()), CocktailShakerScreenHandler.this.getPlayer().getWorld());
                        }
                    },
                    this.getWidth(),
                    this.getHeight(),
                    list,
                    list,
                    inventory,
                    recipeEntry,
                    craftAll,
                    creative
            );
        } finally {
        }

        return var8;
    }
}
