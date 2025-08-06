package net.daplumer.brewing;

import com.mojang.datafixers.util.Function3;
import net.daplumer.brewing.datagen.*;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkCollection;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class BrewingDataGenerator implements DataGeneratorEntrypoint {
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
		addProvider(FermentingRecipeProvider::new);
	}
	protected <T extends DataProvider> T addProvider(Function3<FabricDataOutput, CompletableFuture<RegistryWrapper.WrapperLookup>,AlcoholicDrinkCollection, T> constructor){
		return pack.addProvider((FabricDataGenerator.Pack.RegistryDependentFactory<T>) constructor.curry2().andThen(function -> function.apply(collection)));
	}
}
