package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class BrewingLootTableProvider extends FabricBlockLootTableProvider {
	public BrewingLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(dataOutput, registryLookup);
	}

	@Override
	public void generate() {
		addDrop(BrewersDelightBlocks.DISTILLER);
		addDrop(BrewersDelightBlocks.KEG);
	}
}
