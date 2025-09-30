package net.daplumer.fermenters_delight.initializers;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.*;
import net.minecraft.world.gen.GenerationStep;

public interface FermentersDelightWorldGen {
	static void initialize(){
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			RegistryKey.of(RegistryKeys.PLACED_FEATURE, FermentersDelight.id("disk_salt"))
		);
	}
}
