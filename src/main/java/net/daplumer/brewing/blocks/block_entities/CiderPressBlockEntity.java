package net.daplumer.brewing.blocks.block_entities;

import com.google.common.collect.Comparators;
import com.google.common.collect.Streams;
import com.mojang.serialization.Codec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.screens.CiderPressScreenHandler;
import net.daplumer.brewing.blocks.screens.CocktailShakerScreenHandler;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.daplumer.brewing.recipe.CustomSerializer;
import net.daplumer.brewing.recipe.custom.CiderRecipe;
import net.daplumer.brewing.recipe.custom.CiderRecipeInput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.state.property.Properties;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Stream;

public class CiderPressBlockEntity extends LockableContainerBlockEntity implements SidedInventory, BlockEntityTicker<CiderPressBlockEntity> {
	protected List<ItemStack> itemsToPress = new ArrayList<>(6);
	protected ItemStack ghostStack = ItemStack.EMPTY;
	protected int heldGhostStacks = 0;
	protected ItemStack resultContainers = ItemStack.EMPTY;
	protected ItemStack resultStack = ItemStack.EMPTY;
	protected @Nullable CiderRecipe currentRecipe = null;
	protected long timeUntilRecipeCompletion = 0;

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		itemsToPress =     view.read(   "items_to_press",    Codec.list(ItemStack.OPTIONAL_CODEC, 0, 6)).orElse(new ArrayList<>(6));
		ghostStack =       view.read(   "ghost_stack",       ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		resultContainers = view.read(   "result_containers", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		resultStack =      view.read(   "result_stack",      ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
		currentRecipe =    view.read(   "current_recipe",    Codecs.optional(CustomSerializer.CIDER_PRESS_RECIPE_CODEC.codec())).orElse(Optional.empty()).orElse(null);
		heldGhostStacks =           view.getInt( "held_ghost_stacks", 0);
		timeUntilRecipeCompletion = view.getLong("time_until_recipe_completion", 0);
	}

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.put("items_to_press",    Codec.list(ItemStack.OPTIONAL_CODEC, 0, 6),itemsToPress);
		view.put("ghost_stack",       ItemStack.OPTIONAL_CODEC,ghostStack);
		view.put("result_containers", ItemStack.OPTIONAL_CODEC,resultContainers);
		view.put("result_stack",      ItemStack.OPTIONAL_CODEC,resultStack);
		view.put("current_recipe", Codecs.optional(CustomSerializer.CIDER_PRESS_RECIPE_CODEC.codec()),Optional.ofNullable(currentRecipe));
		view.putInt("held_ghost_stacks", heldGhostStacks);
		view.putLong("time_until_recipe_completion", timeUntilRecipeCompletion);
	}

	public CiderPressBlockEntity(BlockPos blockPos, BlockState blockState) {
		super(Brewing.CIDER_PRESS_BLOCK_ENTITY_TYPE, blockPos, blockState);
	}

	@Override
	protected Text getContainerName() {
		return Text.translatable("container.brewing_cider_press");
	}

	@Override
	protected DefaultedList<ItemStack> getHeldStacks() {
		return DefaultedList.copyOf(ItemStack.EMPTY, Streams.concat(Stream.of(resultStack,ghostStack,resultContainers),itemsToPress.stream()).toArray(ItemStack[]::new));
	}

	@Override
	protected void setHeldStacks(DefaultedList<ItemStack> inventory) {
		resultStack = inventory.get(0);
		ghostStack = inventory.get(1);
		heldGhostStacks = ghostStack.getCount();
		resultContainers = inventory.get(2);
		itemsToPress = inventory.subList(3,9);
	}

	@Override
	protected ScreenHandler createScreenHandler(int syncId, PlayerInventory playerInventory) {
		return new CiderPressScreenHandler(syncId,playerInventory);
	}
	protected void updateOutputs(){
		if(heldGhostStacks == 0 || currentRecipe == null) return;
		if(!currentRecipe.getResultContainer().test(resultContainers) || currentRecipe.getResult().copyWithCount(1) != resultStack.copyWithCount(1)) return;
		int stacksTransferred = Math.min(Math.min(heldGhostStacks, resultContainers.getCount()),ghostStack.getMaxCount() - resultStack.getCount());
		resultStack.increment(stacksTransferred);
		resultContainers.decrement(stacksTransferred);
		heldGhostStacks -= stacksTransferred;
		if(heldGhostStacks == 0) currentRecipe = null;
	}
	protected void tryFindRecipe(){
		if(currentRecipe != null || getWorld() == null || getWorld().getServer() == null) return;
		currentRecipe = getWorld().getServer().getRecipeManager().getFirstMatch(CustomRecipeTypes.CIDER_PRESSING, CiderRecipeInput.of(itemsToPress), getWorld()).map(RecipeEntry::value).orElse(null);
		if(currentRecipe != null) timeUntilRecipeCompletion = currentRecipe.getRecipeTime();
	}
	protected boolean isCraftingRecipe(){
		return currentRecipe != null && heldGhostStacks == 0;
	}


	/**
	 * Ticks the block entity.
	 *
	 * @param world
	 * @param pos
	 * @param state
	 * @param blockEntity
	 */
	@Override
	public void tick(World world, BlockPos pos, BlockState state, CiderPressBlockEntity blockEntity) {
		tryFindRecipe();
		updateOutputs();
		if(isCraftingRecipe()) if(timeUntilRecipeCompletion-- == 0){
			heldGhostStacks = currentRecipe.getRecipeCount();
			ghostStack = currentRecipe.getResult();
			itemsToPress.forEach(stack -> {if(stack.getCount() == 1) stack = stack.getRecipeRemainder(); else stack.decrement(1);});
		}

	}

	/**
	 * {@return the available slot positions that are reachable from a given side}
	 *
	 * @param side
	 */
	@Override
	public int[] getAvailableSlots(Direction side) {
		if(side == Direction.DOWN) return new int[]{0};
		if(side == getCachedState().get(Properties.HORIZONTAL_FACING).getOpposite()) return new int[]{2};
		return new int[]{3,4,5,6,7,8};
	}

	/**
	 * {@return whether the given stack can be inserted into this inventory
	 * at the specified slot position from the given direction}
	 *
	 * @param slot
	 * @param stack
	 * @param dir
	 */
	@Override
	public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
		return switch (slot){
			case 0,1 -> false;
			case 2 -> true;
			default -> getStack(slot).isEmpty();
		};
	}

	/**
	 * {@return whether the given stack can be removed from this inventory at the
	 * specified slot position from the given direction}
	 *
	 * @param slot
	 * @param stack
	 * @param dir
	 */
	@Override
	public boolean canExtract(int slot, ItemStack stack, Direction dir) {
		return slot == 0 && dir == Direction.DOWN;
	}

	/**
	 * {@return the size of the inventory}
	 *
	 * <p>The inventory should support the slot ID from {@code 0} to {@code size() - 1}.
	 * This should remain constant throughout the inventory's lifetime.
	 */
	@Override
	public int size() {
		return 9;
	}
}
