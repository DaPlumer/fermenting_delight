package net.daplumer.brewers_delight.datagen.tags;

import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;

import java.util.concurrent.CompletableFuture;

public class BrewingBLockTagProvider extends FabricTagProvider.BlockTagProvider {
	public BrewingBLockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getTagBuilder(BlockTags.PICKAXE_MINEABLE).add(Registries.BLOCK.getId(BrewersDelightBlocks.DISTILLER));
		valueLookupBuilder(BlockTags.AXE_MINEABLE).add(BrewersDelightBlocks.KEG,BrewersDelightBlocks.CHILI_CRATE);
		valueLookupBuilder(BlockTags.SHOVEL_MINEABLE).add(BrewersDelightBlocks.SALT_BLOCK);
		getTagBuilder(BlockTags.NEEDS_STONE_TOOL).add(Registries.BLOCK.getId(BrewersDelightBlocks.DISTILLER));
		valueLookupBuilder(CommonTags.STORAGE_BLOCKS_CHILI).add(BrewersDelightBlocks.CHILI_CRATE);
		valueLookupBuilder(CommonTags.STORAGE_BLOCKS_SALT).add(BrewersDelightBlocks.SALT_BLOCK);
		valueLookupBuilder(BlockTags.CLIMBABLE).add(BrewersDelightBlocks.PEPPER_PLANT, BrewersDelightBlocks.PEPPER_PLANT_END);
		valueLookupBuilder(ConventionalBlockTags.STORAGE_BLOCKS).addTag(CommonTags.STORAGE_BLOCKS_CHILI).addTag(CommonTags.STORAGE_BLOCKS_SALT);

 	}
}
