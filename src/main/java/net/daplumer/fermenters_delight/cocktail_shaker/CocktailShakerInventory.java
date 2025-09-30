package net.daplumer.fermenters_delight.cocktail_shaker;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.CocktailShakerBlockEntity;
import net.daplumer.fermenters_delight.recipe.custom.CocktailRecipeInput;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.RecipeFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class CocktailShakerInventory implements RecipeInputInventory {
	private final ArrayList<ItemStack> toppings;
	private final ArrayList<ItemStack> drinks;
	private Optional<CocktailShakerBlockEntity> blockEntity;
	public CocktailShakerInventory(){
		this(Collections.nCopies(2, ItemStack.EMPTY), Collections.nCopies(6, ItemStack.EMPTY));
	}
	public CocktailShakerInventory(List<ItemStack> toppings, List<ItemStack> drinks){
		this.toppings = new ArrayList<>(toppings);
		this.drinks = new ArrayList<>(drinks);
		if(toppings.size() != 2) throw new RuntimeException("size of toppings list is not equal to 2, instead it is " + toppings.size());
		if(drinks.size() != 6) throw new RuntimeException("size of drinks list is not equal to 6, instead it is " + drinks.size());
		blockEntity = Optional.empty();
	}
	public void setBlockEntity(CocktailShakerBlockEntity blockEntity){
		this.blockEntity = Optional.of(blockEntity);
	}
	@Override
	public int getWidth() {
		return 2;
	}
	@Override
	public int getHeight() {
		return 4;
	}
	@Override
	public List<ItemStack> getHeldStacks() {
		ArrayList<ItemStack> stacks = new ArrayList<>(drinks);
		stacks.addAll(toppings);
		return stacks;
	}
	@Override
	public int size() {
		return 8;
	}
	@Override
	public boolean isEmpty() {
		return toppings.stream().allMatch(ItemStack::isEmpty) && drinks.stream().allMatch(ItemStack::isEmpty);
	}
	@Override
	public ItemStack getStack(int slot) {
		return slot < 2 ? toppings.get(slot) : drinks.get(slot - 2);
	}

	@Override
	public ItemStack removeStack(int slot, int amount) {
		ItemStack itemRemoved = getStack(slot);
		itemRemoved = itemRemoved.copyWithCount(Math.min(itemRemoved.getCount(), amount));
		getStack(slot).decrement(amount);
		return itemRemoved;
	}

	@Override
	public ItemStack removeStack(int slot) {
		ItemStack stack = getStack(slot);
		setStack(slot, ItemStack.EMPTY);
		return stack;
	}
	@Override
	public void setStack(int slot, ItemStack stack) {
		if(slot < 2) toppings.set(slot, stack);
		else drinks.set(slot - 2, stack);

	}
	@Override
	public void markDirty() {
		blockEntity.ifPresent(BlockEntity::markDirty);
	}
	@Override
	public boolean canPlayerUse(PlayerEntity player) {
		return true;
	}

	@Override
	public void provideRecipeInputs(RecipeFinder finder) {
		forEachInput(finder::addInput);
	}
	public void forEachInput(Consumer<ItemStack> consumer){
		toppings.forEach(consumer);
		drinks.forEach(consumer);
	}

	@Override
	public void clear() {
		forEachInput(stack -> stack.setCount(0));
	}
	public List<ItemStack> getToppings(){
		return toppings;
	}
	public List<ItemStack> getDrinks(){
		return drinks;
	}
	public static final Codec<CocktailShakerInventory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			net.minecraft.item.ItemStack.OPTIONAL_CODEC.listOf(0,2).fieldOf("toppings").forGetter(CocktailShakerInventory::getToppings),
			net.minecraft.item.ItemStack.OPTIONAL_CODEC.listOf(0,6).fieldOf("drinks").forGetter(CocktailShakerInventory::getDrinks)
	).apply(instance, CocktailShakerInventory::new));
	public static final PacketCodec<RegistryByteBuf, CocktailShakerInventory> PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.<RegistryByteBuf, ItemStack>toList(2).apply(net.minecraft.item.ItemStack.OPTIONAL_PACKET_CODEC), CocktailShakerInventory::getToppings,
			PacketCodecs.<RegistryByteBuf, ItemStack>toList(6).apply(net.minecraft.item.ItemStack.OPTIONAL_PACKET_CODEC), CocktailShakerInventory::getDrinks,
			CocktailShakerInventory::new
	);
	public CocktailRecipeInput asRecipeInput(){
		return CocktailRecipeInput.of(toppings, drinks);
	}
}
