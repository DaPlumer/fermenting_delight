package net.daplumer.fermenters_delight.datagen.tags;

import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;

import java.util.concurrent.CompletableFuture;

public class FermentingBLockTagProvider extends FabricTagProvider.BlockTagProvider {
	public FermentingBLockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getTagBuilder(BlockTags.PICKAXE_MINEABLE).add(Registries.BLOCK.getId(FermentersDelightBlocks.DISTILLER));
		valueLookupBuilder(BlockTags.AXE_MINEABLE).add(FermentersDelightBlocks.KEG,FermentersDelightBlocks.CHILI_CRATE);
		valueLookupBuilder(BlockTags.SHOVEL_MINEABLE).add(FermentersDelightBlocks.SALT_BLOCK);
		getTagBuilder(BlockTags.NEEDS_STONE_TOOL).add(Registries.BLOCK.getId(FermentersDelightBlocks.DISTILLER));
		valueLookupBuilder(CommonTags.STORAGE_BLOCKS_CHILI).add(FermentersDelightBlocks.CHILI_CRATE);
		valueLookupBuilder(CommonTags.STORAGE_BLOCKS_SALT).add(FermentersDelightBlocks.SALT_BLOCK);
		valueLookupBuilder(BlockTags.CLIMBABLE).add(FermentersDelightBlocks.PEPPER_PLANT, FermentersDelightBlocks.PEPPER_PLANT_END);
		valueLookupBuilder(ConventionalBlockTags.STORAGE_BLOCKS).addTag(CommonTags.STORAGE_BLOCKS_CHILI).addTag(CommonTags.STORAGE_BLOCKS_SALT);

 	}
}
