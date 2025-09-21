package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.blocks.pepper.PepperPlant;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewers_delight.initializers.BrewersDelightBlocks.*;

public class BrewingLootTableProvider extends FabricBlockLootTableProvider {
	public BrewingLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(dataOutput, registryLookup);
	}

	@Override
	public void generate() {
		addDrop(DISTILLER);
		addDrop(KEG);
		addDrop(CHILI_CRATE);
		addDrop(PEPPER_PLANT,
			LootTable.builder()
				.pool(LootPool.builder().with(ItemEntry.builder(ModItems.ROPE.get()).build()))
			.pool(
				LootPool.builder()
					.with(ItemEntry.builder(BrewersDelightItems.CHILI_PEPPER)).rolls(ConstantLootNumberProvider.create(3))
					.conditionally(BlockStatePropertyLootCondition.builder(PEPPER_PLANT).properties(StatePredicate.Builder.create().exactMatch(PepperPlant.GROWTH, 3)))
			)
		);
		addDrop(PEPPER_PLANT_END, ModItems.ROPE.get());
		addDrop(SALT_BLOCK, LootTable.builder()
			.pool(addSurvivesExplosionCondition(SALT_BLOCK, LootPool.builder().conditionally(createSilkTouchCondition()).rolls(ConstantLootNumberProvider.create(1)).with(ItemEntry.builder(SALT_BLOCK))))
			.pool( this.addSurvivesExplosionCondition(BrewersDelightItems.SALT, LootPool.builder().conditionally(createSilkTouchCondition().invert()).rolls(ConstantLootNumberProvider.create(4.0F)).with(ItemEntry.builder(BrewersDelightItems.SALT)))));
	}
}
