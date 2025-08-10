package net.daplumer.brewing.datagen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.brewing.datagen.tools.FermentingRecipeGenerator;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewing.datagen.BrewingAlcoholicDrinkDataProvider.*;

public class FermentingRecipeProvider extends FabricRecipeProvider {
	private final AlcoholicDrinkCollection collection;
	public FermentingRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(output, registriesFuture);
		this.collection = collection;
	}
	@Override
	protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
		return new FermentingRecipeGenerator(registryLookup, exporter, collection) {
			@Override
			public void generate() {
				offer(new FermentationRecipe("cider", Ingredient.ofItem(ModItems.APPLE_CIDER.get()), getDrink(hard(APPLE_CIDER))));
				offerCider(CHORUS_CIDER);
				offerCider(GOLDEN_CIDER);
				offerCider(SCULK_CIDER);
			}
		};
	}

	@Override
	public String getName() {
		return "BrewingFermentingRecipeProvider";
	}
}
