package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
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
		getTagBuilder(BlockTags.AXE_MINEABLE).add(Registries.BLOCK.getId(BrewersDelightBlocks.KEG));
		getTagBuilder(BlockTags.NEEDS_STONE_TOOL).add(Registries.BLOCK.getId(BrewersDelightBlocks.DISTILLER));
 	}
}
