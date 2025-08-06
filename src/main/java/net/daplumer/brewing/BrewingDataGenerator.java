package net.daplumer.brewing;

import net.daplumer.brewing.datagen.*;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class BrewingDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(BrewingAlcoholicDrinkDataProvider::new);
		pack.addProvider(ModelGen::new);
		pack.addProvider(Recipe::new);
		pack.addProvider(CocktailRecipeGeneration::new);
		pack.addProvider(BrewingAlcoholTagBuilder::new);
		pack.addProvider(FermentingRecipeProvider::new);
	}
}
