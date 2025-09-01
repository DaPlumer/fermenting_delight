package net.daplumer.brewers_delight.cocktail_shaker;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.brewers_delight.blocks.custom.AlcoholCupBlock;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.function.Predicate;

import static net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes.*;

public class CocktailShakerItem extends BlockItem {
	public CocktailShakerItem(Settings settings) {
		super(BrewersDelightBlocks.COCKTAIL_SHAKER, settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		TriState state = tryFillCup(context);
		if(state == TriState.TRUE) return ActionResult.SUCCESS;
		if(state == TriState.FALSE) return ActionResult.FAIL;
		return super.useOnBlock(context);
	}

	/**
	 * tries to fill a cup at the block position specified by the context given from the current data in the cocktail shaker
	 * @param context
	 * @return if the user of this function should continue running, return a failure, or return a success
	 */
	public TriState tryFillCup(ItemUsageContext context){
		World world = context.getWorld();
		BlockState state = world.getBlockState(context.getBlockPos()); // the block being replaced
		ItemStack stack = context.getStack(); // this stack
		if(!state.isOf(BrewersDelightBlocks.ALCOHOL_CUP) |! stack.contains(HELD_RECIPE) || context.getPlayer() == null) return TriState.DEFAULT;
		CocktailRecipe recipe = stack.get(HELD_RECIPE); // the result of the current recipe, this should be set by whatever creates the itemStack
		//noinspection DataFlowIssue
		AlcoholicDrinkData drinkData = AlcoholicDrinkDataSerialization.getData(recipe.result());
		AlcoholCup cup = state.get(AlcoholCupBlock.CUP_PROPERTY);
		if(cup != drinkData.alcoholCup()) return TriState.FALSE;
		int remainingDrinks = getRemainingDrinks(stack,context.getPlayer());
		if(remainingDrinks == 0) return TriState.FALSE;//if there are no drinks to fil the cup with, fail the action
		remainingDrinks--;
		if(remainingDrinks != 0) stack.set(HELD_DRINKS, remainingDrinks); else stack.remove(HELD_DRINKS);//update the drinks in the stack
		//replace the block being filled with the drink inside the cocktail shaker
		Direction facing = state.get(Properties.HORIZONTAL_FACING);
		world.setBlockState(context.getBlockPos(), BrewersDelightBlocks.ALCOHOL_DRINK.getDefaultState().with(Properties.HORIZONTAL_FACING, facing));//replace the block
		AlcoholicDrinkBlockEntity drinkEntity = world.getBlockEntity(context.getBlockPos(), BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).orElseThrow();
		drinkEntity.setData(drinkData);
		drinkEntity.markDirty(); // set the drink to the current drink
		return TriState.TRUE;
	}

	/**
	 * gets the number of drinks that can be placed and try to craft more drinks if there are none
	 * @param stack the stack holding drinks
	 * @param entity the entity to give the bottles of the drinks that are used in the cocktail shaker
	 * @return the number of drinks that can be placed without crafting more drinks
	 */
	int getRemainingDrinks(ItemStack stack, LivingEntity entity){
		int remainingDrinks = stack.getOrDefault(HELD_DRINKS, 0); // drinks held within the cocktail shaker currently
		CocktailShakerInventory inventory = stack.get(INVENTORY);
		if(remainingDrinks == 0){ //runs if more drinks need to be crafted
			//noinspection DataFlowIssue
			if(!stack.get(HELD_RECIPE).matches(inventory.asRecipeInput(), entity.getWorld())) return 0;
			remainingDrinks += (int) inventory.getDrinks().stream().parallel().filter(Predicate.not(ItemStack::isEmpty)).count();
			inventory.forEachInput(input -> {entity.giveOrDropStack(input.getRecipeRemainder()); input.decrement(1);});
			stack.set(INVENTORY, inventory);
		}
		return remainingDrinks;
	}



	@Override
	protected boolean canPlace(ItemPlacementContext context, BlockState state) {
		if(context.getStack().contains(HELD_DRINKS)) return false;
		if(context.getWorld().getBlockState(context.getBlockPos()).isOf(BrewersDelightBlocks.ALCOHOL_CUP)) return false;
		return super.canPlace(context, state);
	}

	@Override
	public Optional<TooltipData> getTooltipData(ItemStack stack) {
		return Optional.of(new CocktailShakerTooltipData(stack));
	}

	@Override
	public ItemStack getDefaultStack() {
		ItemStack stack = super.getDefaultStack();
		stack.set(INVENTORY, new CocktailShakerInventory());
		return stack;
	}
}
