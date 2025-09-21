package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.blocks.pepper.PepperPlant;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.CaveVines;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LootPoolEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.concurrent.CompletableFuture;

public class BrewingLootTableProvider extends FabricBlockLootTableProvider {
	public BrewingLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(dataOutput, registryLookup);
	}

	@Override
	public void generate() {
		addDrop(BrewersDelightBlocks.DISTILLER);
		addDrop(BrewersDelightBlocks.KEG);
		addDrop(BrewersDelightBlocks.CHILI_CRATE);
		addDrop(BrewersDelightBlocks.PEPPER_PLANT,
			LootTable.builder()
				.pool(LootPool.builder().with(ItemEntry.builder(ModItems.ROPE.get()).build()))
			.pool(
				LootPool.builder()
					.with(ItemEntry.builder(BrewersDelightItems.CHILI_PEPPER)).rolls(ConstantLootNumberProvider.create(3))
					.conditionally(BlockStatePropertyLootCondition.builder(BrewersDelightBlocks.PEPPER_PLANT).properties(StatePredicate.Builder.create().exactMatch(PepperPlant.GROWTH, 3)))
			)
		);
		addDrop(BrewersDelightBlocks.PEPPER_PLANT_END, ModItems.ROPE.get());
	}
}
