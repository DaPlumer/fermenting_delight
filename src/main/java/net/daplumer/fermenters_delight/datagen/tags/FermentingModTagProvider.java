package net.daplumer.fermenters_delight.datagen.tags;

import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.registry.RegistryWrapper;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.fermenters_delight.datagen.tags.CommonTags.CHILI_FLAKES;
import static net.daplumer.fermenters_delight.datagen.tags.CommonTags.SALT;
import static net.daplumer.fermenters_delight.datagen.tags.CommonTags.*;
import static net.daplumer.fermenters_delight.initializers.FermentersDelightItems.*;
import static vectorwing.farmersdelight.common.registry.ModItems.*;

public class FermentingModTagProvider extends FabricTagProvider.ItemTagProvider {
	public FermentingModTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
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
		valueLookupBuilder(SALT).add(FermentersDelightItems.SALT);
		valueLookupBuilder(CHILI_FLAKES).add(FermentersDelightItems.CHILI_FLAKES);
		valueLookupBuilder(SPICES).addTag(SALT).addTag(CHILI_FLAKES);
		valueLookupBuilder(FOODS_CHILI).add(CHILI_PEPPER);
		valueLookupBuilder(CHILI_CROPS).add(CHILI_PEPPER);
		valueLookupBuilder(ConventionalItemTags.CROPS).addTag(CHILI_CROPS);
		valueLookupBuilder(STORAGE_BLOCKS_ITEM_CHILI).add(FermentersDelightBlocks.CHILI_CRATE.asItem());
		valueLookupBuilder(STORAGE_BLOCKS_ITEM_SALT).add(FermentersDelightBlocks.SALT_BLOCK.asItem());
		valueLookupBuilder(ConventionalItemTags.STORAGE_BLOCKS).addTag(STORAGE_BLOCKS_ITEM_CHILI).addTag(STORAGE_BLOCKS_ITEM_SALT);
		valueLookupBuilder(ConventionalItemTags.SEEDS).add(FermentersDelightItems.CHILI_FLAKES);
		valueLookupBuilder(ConventionalItemTags.FOODS).addTag(FOODS_CHILI).add(UNFERMENTED_KIMCHI, KIMCHI, KIMCHI_SSAMBAP, RICE_CURRY);
	}
}
