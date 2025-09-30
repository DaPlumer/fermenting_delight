package net.daplumer.fermenters_delight;

import com.mojang.datafixers.util.Function3;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.fermenters_delight.datagen.*;
import net.daplumer.fermenters_delight.datagen.tags.FermentingBLockTagProvider;
import net.daplumer.fermenters_delight.datagen.tags.FermentingModTagProvider;
import net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.fermenters_delight.datagen.tools.DrinkModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.daplumer.fermenters_delight.mashes.Mashes.*;

@SuppressWarnings("SameParameterValue")
public class FermentersDelightDataGenerator implements DataGeneratorEntrypoint {
	private FabricDataGenerator.Pack pack;
	private AlcoholicDrinkCollection collection;
	private ArrayList<Identifier> identifiers;
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		pack = fabricDataGenerator.createPack();
		collection = new AlcoholicDrinkCollection(fabricDataGenerator);
		pack.addProvider(ModelGen::new);
		pack.addProvider(FermentingModTagProvider::new);
		pack.addProvider(FermentingBLockTagProvider::new);
		pack.addProvider(FermentingLootTableProvider::new);
		addProvider(FermentingAlcoholicDrinkDataProvider::new);
		addProvider(FermentingRecipeProvider::new);
		pack.addProvider(FermentingAdvancementProvider::new);
		addFermentableMashes(
				CORAL_MASH,
				KELP_MASH,
				MOSS_MASH,
				RICE_MASH,
				VODKA_MASH,
				WARPED_MASH,
				WHISKEY_MASH,
				RUM_MASH,
				PINE_MASH,
				FermentersDelight.id("default")
		);
		addDrinkModels("Brewer's Delight Drinks", BEER_MASH, MOREL_MASH);
	}
	protected void addFermentableMashes(Identifier...fermentable){
		identifiers = collection.getEntryMap().values().stream().map(AlcoholicDrinkData::modelId).distinct().collect(Collectors.toCollection(ArrayList::new));
		identifiers.addAll(Arrays.stream(fermentable).flatMap(id -> Stream.of(id, fermented(id))).toList());
	}
	protected void addDrinkModels(String name, Identifier... mashes){
		identifiers.addAll(List.of(mashes));
		identifiers.addAll(AlcoholicDrinkDataSerialization.HIDDEN_ALCOHOLS.stream().map(AlcoholicDrinkData::modelId).toList());
		identifiers.addAll(Arrays.stream(AlcoholCup.values()).map(AlcoholCup::getModelId).toList());
		pack.addProvider(DrinkModelProvider.of(name, identifiers.toArray(Identifier[]::new)));
	}
	protected <T extends DataProvider> void addProvider(Function3<FabricDataOutput, CompletableFuture<RegistryWrapper.WrapperLookup>,AlcoholicDrinkCollection, T> constructor){
		pack.addProvider(constructor.curry2().andThen(function -> function.apply(collection))::apply);
	}

}
