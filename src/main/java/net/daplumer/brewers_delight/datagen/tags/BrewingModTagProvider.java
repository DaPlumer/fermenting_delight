package net.daplumer.brewers_delight.datagen.tags;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewers_delight.datagen.tags.CommonTags.*;
import static net.daplumer.brewers_delight.datagen.tags.CommonTags.CHILI_FLAKES;
import static net.daplumer.brewers_delight.datagen.tags.CommonTags.SALT;
import static net.daplumer.brewers_delight.initializers.BrewersDelightItems.*;
import static vectorwing.farmersdelight.common.registry.ModItems.*;

public class BrewingModTagProvider extends FabricTagProvider.ItemTagProvider {
	public BrewingModTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture, new BlockTagProvider(output, registriesFuture) {
			@Override
			protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
			}
		});
	}
	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		valueLookupBuilder(ConventionalItemTags.DRINKS).add(ALCOHOL_DRINK, APPLE_CIDER.get(), MELON_JUICE.get() );
		valueLookupBuilder(ConventionalItemTags.MILK_DRINKS).add(MILK_BOTTLE.get());
		valueLookupBuilder(ModTags.SERVING_CONTAINERS).add(ALCOHOL_CUP.asItem());
		valueLookupBuilder(ConventionalItemTags.STORAGE_BLOCKS).addTag(STORAGE_BLOCKS_ITEM_CHILI);
		valueLookupBuilder(SALT).add(BrewersDelightItems.SALT);
		valueLookupBuilder(CHILI_FLAKES).add(BrewersDelightItems.CHILI_FLAKES);
		valueLookupBuilder(SPICES).addTag(SALT).addTag(CHILI_FLAKES);
		valueLookupBuilder(FOODS_CHILI).add(CHILI_PEPPER);
		valueLookupBuilder(CHILI_CROPS).add(CHILI_PEPPER);
		valueLookupBuilder(ConventionalItemTags.CROPS).addTag(CHILI_CROPS);
		valueLookupBuilder(STORAGE_BLOCKS_ITEM_CHILI).add(BrewersDelightBlocks.CHILI_CRATE.asItem());
		valueLookupBuilder(ConventionalItemTags.SEEDS).add(BrewersDelightItems.CHILI_FLAKES);
		valueLookupBuilder(ConventionalItemTags.FOODS).addTag(FOODS_CHILI).add(UNFERMENTED_KIMCHI);
	}
}
