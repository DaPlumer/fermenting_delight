package net.daplumer.brewing;

import net.daplumer.brewing.datagen.ModelGen;
import net.daplumer.brewing.datagen.Recipe;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class BrewingDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(ModelGen::new);
		pack.addProvider(Recipe::new);
	}
}
