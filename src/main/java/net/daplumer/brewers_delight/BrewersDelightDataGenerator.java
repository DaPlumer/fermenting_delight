package net.daplumer.brewers_delight;

import com.mojang.datafixers.util.Function3;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.datagen.*;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.brewers_delight.datagen.tools.DrinkModelProvider;
import net.daplumer.brewers_delight.mashes.Mashes;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider.*;
import static net.daplumer.brewers_delight.mashes.Mashes.*;

public class BrewersDelightDataGenerator implements DataGeneratorEntrypoint {
	private FabricDataGenerator.Pack pack;
	private AlcoholicDrinkCollection collection;
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		pack = fabricDataGenerator.createPack();
		collection = new AlcoholicDrinkCollection(fabricDataGenerator);
		addProvider(BrewingAlcoholicDrinkDataProvider::new);
		addProvider(BrewingAlcoholTagBuilder::new);
		pack.addProvider(ModelGen::new);
		pack.addProvider(Recipe::new);
		pack.addProvider(CocktailRecipeGeneration::new);
		addProvider(BrewingRecipeProvider::new);
		addDrinkModels(
				"Brewer's Delight Drinks",
				MOSS_MASH,
				KELP_MASH,
				fermented(KELP_MASH),
				fermented(MOSS_MASH)
		);
	}
	protected void addDrinkModels(String name, Identifier... mashes){
		final List<Identifier> identifiers = new ArrayList<>(List.of(mashes));
		identifiers.addAll(collection.getEntryMap().values().stream().map(AlcoholicDrinkData::modelId).collect(Collectors.toSet()));

		pack.addProvider(DrinkModelProvider.of(name, identifiers.toArray(Identifier[]::new)));
	}
	protected <T extends DataProvider> T addProvider(Function3<FabricDataOutput, CompletableFuture<RegistryWrapper.WrapperLookup>,AlcoholicDrinkCollection, T> constructor){
		return pack.addProvider(constructor.curry2().andThen(function -> function.apply(collection))::apply);
	}
	protected <T extends DataProvider> T addProvider(BiFunction<FabricDataOutput, AlcoholicDrinkCollection, T> constructor){
		return pack.addProvider((FabricDataOutput output) -> constructor.apply(output,collection));
	}
}
