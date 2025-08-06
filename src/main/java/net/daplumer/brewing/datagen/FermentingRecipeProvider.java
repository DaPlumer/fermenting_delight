package net.daplumer.brewing.datagen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.datagen.tools.FermentingRecipeGenerator;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewing.datagen.BrewingAlcoholicDrinkDataProvider.*;

public class FermentingRecipeProvider extends FabricRecipeProvider {
	public FermentingRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture);
	}
	@Override
	protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
		return new FermentingRecipeGenerator(registryLookup, exporter) {
			@Override
			public void generate() {

				RegistryWrapper.Impl<AlcoholicDrinkData> DRINKS = registryLookup.getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
				offer(new FermentationRecipe("cider", ingredientOfEntry(RegistryEntry.of(MAP.get( APPLE_CIDER))), AlcoholicDrink.ofData(MAP.get(HARD_APPLE_CIDER))));
				offer(new FermentationRecipe("cider", ingredientOfEntry(RegistryEntry.of(MAP.get( CHORUS_CIDER))), AlcoholicDrink.ofData(MAP.get(HARD_CHORUS_CIDER))));
			}
		};
	}

	@Override
	public String getName() {
		return "BrewingFermentingRecipeProvider";
	}
}
