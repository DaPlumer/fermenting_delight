package net.daplumer.brewers_delight.initializers;

import net.daplumer.brewers_delight.BrewersDelight;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.*;
import net.minecraft.world.gen.GenerationStep;

public interface BrewersDelightWorldGen {
	static void initialize(){
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			RegistryKey.of(RegistryKeys.PLACED_FEATURE, BrewersDelight.id("disk_salt"))
		);
	}
}
