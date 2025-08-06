package net.daplumer.brewing.blocks.screens;

import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.daplumer.brewing.recipe.custom.CiderRecipe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeBookType;
import net.minecraft.screen.AbstractCraftingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;

import java.util.List;
import java.util.stream.Stream;

public class CiderPressScreenHandler extends AbstractCraftingScreenHandler {
	private final ScreenHandlerContext context;
	private final PlayerEntity player;
	public CiderPressScreenHandler(int syncId, PlayerInventory playerInventory){
		this(syncId,playerInventory,ScreenHandlerContext.EMPTY);
	}
	public CiderPressScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
		super(ScreenHandlers.CIDER_PRESS, syncId, 3, 2);
		this.context = context;
		this.player = playerInventory.player;
		addInputSlots(53, 16);
		addResultSlot(player,62, 86);
		addSlot(new Slot(
				craftingResultInventory,
				1,62, 60

		){
					@Override
					public boolean canInsert(ItemStack stack) {
						return false;
					}

					@Override
					public boolean canTakeItems(PlayerEntity playerEntity) {
						return false;
					}
				}
		);
	}

	@Override
	protected void addInputSlots(int x, int y) {
		for (int X = 0; X < getWidth(); X++) {
			for (int Y = 0; Y < getHeight(); Y++) {
				this.addSlot(new Slot(this.craftingInventory, X + Y*getWidth(), x + X * 18, y + Y * 18));
			}
		}
		addSlot(new Slot(craftingInventory,6, 86, 73){
			final Stream<Ingredient> ingredientStream = player.getWorld().getServer().getRecipeManager().getAllOfType(CustomRecipeTypes.CIDER_PRESSING).stream().map(entry -> entry.value().getResultContainer());
			@Override
			public boolean canInsert(ItemStack stack) {
				return ingredientStream.anyMatch(ingredient -> ingredient.test(stack));
			}
		});
	}

	@Override public Slot getOutputSlot() {return getSlot(0);}
	@Override public List<Slot> getInputSlots() {return slots.subList(2,9);}
	@Override protected PlayerEntity getPlayer() {return player;}
	@Override public RecipeBookType getCategory() {return RecipeBookType.CRAFTING;}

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
		ItemStack stack = ItemStack.EMPTY;
		Slot slotTakenFrom = getSlot(slot);
		if(slotTakenFrom.hasStack()){
			ItemStack stackToTransfer = slotTakenFrom.getStack();
			if(slot == 0){
				if(!insertItem(stackToTransfer, 9,43, true)) return ItemStack.EMPTY;
				slotTakenFrom.onQuickTransfer(stackToTransfer, stack);
			} else if (slot == 1) return ItemStack.EMPTY;
			else if (slot == 2){
				if (!insertItem(stackToTransfer, 2, 3,false))return ItemStack.EMPTY;
				slotTakenFrom.onQuickTransfer(stackToTransfer,stack);
			} else if(slot >= 9 && slot < 43){
				if(!insertItem(stackToTransfer, 3,9,false)){
					if(slot < 34){
						if(!insertItem(stackToTransfer, 34,43,false)) return ItemStack.EMPTY;
					} else if ((!insertItem(stackToTransfer, 9,34, false)))return ItemStack.EMPTY;
				}
			} else if (!insertItem(stackToTransfer, 9, 43, false)) return ItemStack.EMPTY;
			if(stackToTransfer.isEmpty()) slotTakenFrom.setStack(ItemStack.EMPTY); else slotTakenFrom.markDirty();
			if(stackToTransfer.getCount() == stack.getCount()) return ItemStack.EMPTY;
			slotTakenFrom.onTakeItem(player, stackToTransfer);
			if(slot == 0) player.dropItem(stackToTransfer, false);
		}
		return stack;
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
