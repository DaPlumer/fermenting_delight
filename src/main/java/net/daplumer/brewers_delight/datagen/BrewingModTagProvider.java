package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class BrewingModTagProvider extends FabricTagProvider.ItemTagProvider {
	public BrewingModTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(output, registriesFuture, null);
	}
	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getTagBuilder(ConventionalItemTags.DRINKS).add(Identifier.of(BrewersDelight.MOD_ID, "alcoholic_drink")).add(Identifier.of(FarmersDelight.MODID,"apple_cider")).add(Identifier.of(FarmersDelight.MODID,"melon_juice"));
		getTagBuilder(ConventionalItemTags.MILK_DRINKS).add(Identifier.of(FarmersDelight.MODID,"milk_bottle"));
		getTagBuilder(ModTags.SERVING_CONTAINERS).add(BrewersDelight.id("mash"));
	}
}
