package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.brewers_delight.datagen.tools.BrewingRecipeGenerator;
import net.daplumer.brewers_delight.recipe.RecipeCategoryType;
import net.daplumer.brewers_delight.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider.*;
import static net.daplumer.brewers_delight.mashes.Mashes.*;

public class BrewingRecipeProvider extends FabricRecipeProvider {
	private final AlcoholicDrinkCollection collection;
	public BrewingRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(output, registriesFuture);
		this.collection = collection;
	}
	@Override
	protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
		return new BrewingRecipeGenerator(registryLookup, exporter, collection) {
			@Override
			public void generate() {
				offer(new FermentationRecipe("cider", Ingredient.ofItem(ModItems.APPLE_CIDER.get()), getDrink(hard(APPLE_CIDER)), RecipeCategoryType.FERMENTING.INSTANCE.getCiders()));
				offerCiderFermenting(CHORUS_CIDER);
				offerCiderFermenting(GOLDEN_CIDER);
				offerCiderFermenting(SCULK_CIDER);

				offerWineFermenting(MELON_WINE,"melon");
				offerWineFermenting(CHORUS_WINE, "chorus");
				offerWineFermenting(GLOW_BERRY_WINE, "glow_berry");
				offerWineFermenting(SWEET_BERRY_WINE,"sweet_berry");

				offerCiderCooking(CHORUS_CIDER, Items.CHORUS_FRUIT);
				offerCiderCooking(GOLDEN_CIDER, Items.GLISTERING_MELON_SLICE);
				offerCiderCooking(SCULK_CIDER, Items.SCULK);

				forMashCooking(KELP_MASH)
						.addIngredient(Items.KELP)
						.addIngredient(Items.KELP)
						.addIngredient(Items.DRIED_KELP)
						.setRecipeBookCategory(CookingPotBookCategory.DRINKS)
						.unlockedByItems("get_kelp",Items.KELP).build(exporter, KELP_MASH);
				offerMashFermenting(KELP_MASH);
				offerFermentedMashDistilling(KELP_MASH, SIRENS_KISS);

				ShapelessRecipeJsonBuilder.create(Registries.ITEM, RecipeCategory.BUILDING_BLOCKS, ModItems.ORGANIC_COMPOST.get(), 1)
						.input(Items.DIRT)
						.input(ModItems.STRAW.get())
						.input(ModItems.STRAW.get())
						.input(BrewersDelight.SLUDGE)
						.input(BrewersDelight.SLUDGE)
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.criterion("has_sludge", InventoryChangedCriterion.Conditions.items(BrewersDelight.SLUDGE.asItem()))
						.criterion("has_straw", InventoryChangedCriterion.Conditions.items(ModItems.STRAW.get()))
						.group("fd_organic_compost")
						.offerTo(exporter, RegistryKey.of(RegistryKeys.RECIPE, Identifier.of(BrewersDelight.MOD_ID, "organic_compost_from_sludge")));
			}
		};
	}

	@Override
	public String getName() {
		return "BrewingFermentingRecipeProvider";
	}
}
