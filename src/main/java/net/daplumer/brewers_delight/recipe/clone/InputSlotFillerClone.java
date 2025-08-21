package net.daplumer.brewers_delight.recipe.clone;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;

import net.daplumer.brewers_delight.blocks.screens.DistillerScreenHandler;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.*;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.input.RecipeInput;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.slot.Slot;

import static net.minecraft.entity.player.PlayerInventory.usableWhenFillingSlot;

public class InputSlotFillerClone<R extends Recipe<?>> {
	private final PlayerInventory inventory;
	private final InputSlotFillerClone.HandlerClone<R> handler;
	private final boolean craftAll;
	private final int width;
	private final int height;
	private final List<Slot> inputSlots;
	private final List<Slot> slotsToReturn;

	public static <I extends RecipeInput, R extends Recipe<I>> AbstractRecipeScreenHandler.PostFillAction fill(
			InputSlotFillerClone.HandlerClone<R> handler,
			int width,
			int height,
			List<Slot> inputSlots,
			List<Slot> slotsToReturn,
			PlayerInventory inventory,
			RecipeEntry<R> recipe,
			boolean craftAll,
			boolean creative
	) {
		InputSlotFillerClone<R> inputSlotFiller = new InputSlotFillerClone<>(handler, inventory, craftAll, width, height, inputSlots, slotsToReturn);
		if (!creative && !inputSlotFiller.canReturnInputs()) {
			return AbstractRecipeScreenHandler.PostFillAction.NOTHING;
		} else {
			RecipeFinderClone recipeFinder = new RecipeFinderClone();
			handler.populateRecipeFinder(recipeFinder);
			return inputSlotFiller.tryFill(recipe, recipeFinder);
		}
	}

	private InputSlotFillerClone(
			InputSlotFillerClone.HandlerClone<R> handler, PlayerInventory inventory, boolean craftAll, int width, int height, List<Slot> inputSlots, List<Slot> slotsToReturn
	) {
		this.handler = handler;
		this.inventory = inventory;
		this.craftAll = craftAll;
		this.width = width;
		this.height = height;
		this.inputSlots = inputSlots;
		this.slotsToReturn = slotsToReturn;
	}

	private AbstractRecipeScreenHandler.PostFillAction tryFill(RecipeEntry<R> recipe, RecipeFinderClone finder) {
		if (finder.isCraftable(recipe.value(), null)) {
			this.fill(recipe, finder);
			this.inventory.markDirty();
			return AbstractRecipeScreenHandler.PostFillAction.NOTHING;
		} else {
			this.returnInputs();
			this.inventory.markDirty();
			return AbstractRecipeScreenHandler.PostFillAction.PLACE_GHOST_RECIPE;
		}
	}

	private void returnInputs() {
		for (Slot slot : this.slotsToReturn) {
			ItemStack itemStack = slot.getStack().copy();
			this.inventory.offer(itemStack, false);
			slot.setStackNoCallbacks(itemStack);
		}

		this.handler.clear();
	}

	private void fill(RecipeEntry<R> recipe, RecipeFinderClone finder) {
		boolean bl = this.handler.matches(recipe);
		int i = finder.countCrafts(recipe.value(), null);
		if (bl) {
			for (Slot slot : this.inputSlots) {
				ItemStack itemStack = slot.getStack();
				if (!itemStack.isEmpty() && Math.min(i, itemStack.getMaxCount()) < itemStack.getCount() + 1) {
					return;
				}
			}
		}

		int j = this.calculateCraftAmount(i, bl);
		List<ItemStack> list = new ArrayList<>();
		if (finder.isCraftable(recipe.value(), j, list::add)) {
			int k = clampToMaxCount(j, list);
			if (k != j) {
				list.clear();
				if (!finder.isCraftable(recipe.value(), k, list::add)) {
					return;
				}
			}

			this.returnInputs();
			RecipeGridAligner.alignRecipeToGrid(
					this.width, this.height, recipe.value(), recipe.value().getIngredientPlacement().getPlacementSlots(), (slotx, index, x, y) -> {
						if (slotx != -1) {
							Slot slot2 = this.inputSlots.get(index);
							ItemStack registryEntry = list.get(slotx);
							int jx = k;

							while (jx > 0) {
								jx = this.fillInputSlot(slot2, registryEntry, jx);
								if (jx == -1) {
									return;
								}
							}
						}
					}
			);
		}
	}

	private static int clampToMaxCount(int count, List<ItemStack> entries) {
		for (ItemStack registryEntry : entries) {
			count = Math.min(count, registryEntry.getMaxCount());
		}

		return count;
	}

	private int calculateCraftAmount(int forCraftAll, boolean match) {
		if (this.craftAll) {
			return forCraftAll;
		} else if (match) {
			int i = Integer.MAX_VALUE;

			for (Slot slot : this.inputSlots) {
				ItemStack itemStack = slot.getStack();
				if (!itemStack.isEmpty() && i > itemStack.getCount()) {
					i = itemStack.getCount();
				}
			}

			if (i != Integer.MAX_VALUE) {
				i++;
			}

			return i;
		} else {
			return 1;
		}
	}

	public int getMatchingSlot(ItemStack item, ItemStack stack) {
		for (int i = 0; i < inventory.getMainStacks().size(); i++) {
			ItemStack itemStack = inventory.getMainStacks().get(i);
			if (!itemStack.isEmpty()
					&& ItemStack.areItemsAndComponentsEqual(item.copyWithCount(1), itemStack.copyWithCount(1))
					&& usableWhenFillingSlot(itemStack)
					&& (stack.isEmpty() || ItemStack.areItemsAndComponentsEqual(stack, itemStack))) {
				return i;
			}
		}

		return -1;
	}

	private int fillInputSlot(Slot slot, ItemStack item, int count) {
		ItemStack itemStack = slot.getStack();
		int i = getMatchingSlot(item, itemStack);
		if (i == -1) {
			return -1;
		} else {
			ItemStack itemStack2 = this.inventory.getStack(i);
			ItemStack itemStack3;
			if (count < itemStack2.getCount()) {
				itemStack3 = this.inventory.removeStack(i, count);
			} else {
				itemStack3 = this.inventory.removeStack(i);
			}

			int j = itemStack3.getCount();
			if (itemStack.isEmpty()) {
				slot.setStackNoCallbacks(itemStack3);
			} else {
				itemStack.increment(j);
			}

			return count - j;
		}
	}

	private boolean canReturnInputs() {
		List<ItemStack> list = Lists.<ItemStack>newArrayList();
		int i = this.getFreeInventorySlots();

		for (Slot slot : this.inputSlots) {
			ItemStack itemStack = slot.getStack().copy();
			if (!itemStack.isEmpty()) {
				int j = this.inventory.getOccupiedSlotWithRoomForStack(itemStack);
				if (j == -1 && list.size() <= i) {
					for (ItemStack itemStack2 : list) {
						if (ItemStack.areItemsEqual(itemStack2, itemStack)
								&& itemStack2.getCount() != itemStack2.getMaxCount()
								&& itemStack2.getCount() + itemStack.getCount() <= itemStack2.getMaxCount()) {
							itemStack2.increment(itemStack.getCount());
							itemStack.setCount(0);
							break;
						}
					}

					if (!itemStack.isEmpty()) {
						if (list.size() >= i) {
							return false;
						}

						list.add(itemStack);
					}
				} else if (j == -1) {
					return false;
				}
			}
		}

		return true;
	}

	private int getFreeInventorySlots() {
		int i = 0;

		for (ItemStack itemStack : this.inventory.getMainStacks()) {
			if (itemStack.isEmpty()) {
				i++;
			}
		}

		return i;
	}

	public interface HandlerClone<T extends Recipe<?>> {
		void populateRecipeFinder(RecipeFinderClone finder);

		void clear();

		boolean matches(RecipeEntry<T> entry);
	}
}
