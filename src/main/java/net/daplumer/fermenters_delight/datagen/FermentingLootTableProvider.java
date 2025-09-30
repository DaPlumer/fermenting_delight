package net.daplumer.fermenters_delight.datagen;

import net.daplumer.fermenters_delight.blocks.pepper.PepperPlant;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.CopyComponentsLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks.*;

public class FermentingLootTableProvider extends FabricBlockLootTableProvider {
	public FermentingLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(dataOutput, registryLookup);
	}

	@Override
	public void generate() {
		addDrop(DISTILLER);
		addDrop(KEG);
		addDrop(CHILI_CRATE);
		addDrop(COCKTAIL_SHAKER);
		addDrop(ALCOHOL_DRINK,LootTable.builder()
			.pool(
				this.addSurvivesExplosionCondition(
					FermentersDelightItems.ALCOHOL_DRINK,
					LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1.0F))
						.with(
							ItemEntry.builder(FermentersDelightItems.ALCOHOL_DRINK)
								.apply(
									CopyComponentsLootFunction.builder(CopyComponentsLootFunction.Source.BLOCK_ENTITY)
										.include(DataComponentTypes.ITEM_NAME)
										.include(DataComponentTypes.ITEM_MODEL)
										.include(FermentersDelightComponentTypes.CONSUME_DATA)
										.include(DataComponentTypes.FOOD)
										.include(DataComponentTypes.CONSUMABLE)
										.include(DataComponentTypes.USE_REMAINDER)
								)
						)
				)
			));
		addDrop(ALCOHOL_CUP,LootTable.builder()
			.pool(
				this.addSurvivesExplosionCondition(
					FermentersDelightItems.ALCOHOL_CUP,
					LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1.0F))
						.with(
							ItemEntry.builder(FermentersDelightItems.ALCOHOL_CUP)
								.apply(
									CopyComponentsLootFunction.builder(CopyComponentsLootFunction.Source.BLOCK_ENTITY)
										.include(FermentersDelightComponentTypes.CUP)
										.include(DataComponentTypes.ITEM_MODEL)
										.include(DataComponentTypes.ITEM_NAME)
								)
						)
				)
			));
		addDrop(PEPPER_PLANT,
			LootTable.builder()
			.pool(
				LootPool.builder()
					.with(ItemEntry.builder(FermentersDelightItems.CHILI_PEPPER)).rolls(ConstantLootNumberProvider.create(3))
					.conditionally(BlockStatePropertyLootCondition.builder(PEPPER_PLANT).properties(StatePredicate.Builder.create().exactMatch(PepperPlant.GROWTH, 3)))
			)
		);
		addDrop(SALT_BLOCK, LootTable.builder()
			.pool(addSurvivesExplosionCondition(SALT_BLOCK, LootPool.builder().conditionally(createSilkTouchCondition()).rolls(ConstantLootNumberProvider.create(1)).with(ItemEntry.builder(SALT_BLOCK))))
			.pool( this.addSurvivesExplosionCondition(FermentersDelightItems.SALT, LootPool.builder().conditionally(createSilkTouchCondition().invert()).rolls(ConstantLootNumberProvider.create(4.0F)).with(ItemEntry.builder(FermentersDelightItems.SALT)))));
	}
}
