package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.concurrent.CompletableFuture;

public class BrewingModTagProvider extends FabricTagProvider.ItemTagProvider {
	public BrewingModTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture, null);
	}
	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getTagBuilder(ConventionalItemTags.DRINKS).add(Identifier.of(BrewersDelight.MOD_ID, "alcoholic_drink"));
		getTagBuilder(ConventionalItemTags.MILK_DRINKS).add(Identifier.of(FarmersDelight.MODID,"milk_bottle"));
	}
}
