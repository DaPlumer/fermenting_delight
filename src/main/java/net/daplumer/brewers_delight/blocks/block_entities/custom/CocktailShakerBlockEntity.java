package net.daplumer.brewers_delight.blocks.block_entities.custom;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.cocktail_shaker.CocktailShakerInventory;
import net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipeInput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;

import java.util.Optional;

public class CocktailShakerBlockEntity extends BlockEntity{
	public CocktailShakerInventory inventory;

	public static void init(){}

	public CocktailShakerBlockEntity(BlockPos pos, BlockState state) {
		super(BrewersDelight.COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE, pos, state);
		this.inventory = new CocktailShakerInventory();
	}


	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		inventory = view.read("inventory", CocktailShakerInventory.CODEC).orElse(new CocktailShakerInventory());
	}

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.put("inventory", CocktailShakerInventory.CODEC, inventory);
	}

	@Override
	protected void addComponents(ComponentMap.Builder builder) {
		super.addComponents(builder);
		builder.add(BrewersDelightComponentTypes.INVENTORY, inventory);
		if(world instanceof ServerWorld serverWorld){
			Optional<RecipeEntry<CocktailRecipe>> recipe =  serverWorld.getRecipeManager().getFirstMatch(ModRecipeTypes.COCKTAIL_STIRRING, CocktailRecipeInput.of(inventory.getToppings(), inventory.getDrinks()), world);
			recipe.ifPresent(entry -> builder.add(BrewersDelightComponentTypes.HELD_RECIPE, entry.value()));
		}
	}

	@Override
	protected void readComponents(ComponentsAccess components) {
		super.readComponents(components);
		inventory = components.get(BrewersDelightComponentTypes.INVENTORY);
		if(inventory == null ) inventory = new CocktailShakerInventory();
		inventory.setBlockEntity(this);
	}
}
