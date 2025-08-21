package net.daplumer.brewers_delight;

import net.daplumer.brewers_delight.alcohol.*;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.brewers_delight.alcohol.effects.custom.PestilenceEffect;
import net.daplumer.brewers_delight.alcohol.ordering.DataOrderingTreeNodeKt;
import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholCupBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.DistillerBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.KegBlockEntity;
import net.daplumer.brewers_delight.blocks.custom.CocktailShaker;
import net.daplumer.brewers_delight.blocks.block_entities.CocktailShakerBlockEntity;
import net.daplumer.brewers_delight.blocks.cocktail_shaker.CocktailShakerItem;
import net.daplumer.brewers_delight.blocks.cocktail_shaker.CocktailShakerTooltipData;
import net.daplumer.brewers_delight.blocks.custom.AlcoholCupBlock;
import net.daplumer.brewers_delight.blocks.custom.AlcoholicDrinkBlock;
import net.daplumer.brewers_delight.blocks.custom.Distiller;
import net.daplumer.brewers_delight.blocks.custom.Keg;
import net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.daplumer.brewers_delight.mashes.Mash;
import net.daplumer.brewers_delight.recipe.ModRecipeCategoriesKt;
import net.daplumer.brewers_delight.recipe.ModRecipeSerializers;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.ingredient.AlcoholicDrinkIngredient;
import net.daplumer.brewers_delight.recipe.ingredient.MashIngredient;
import net.daplumer.data_modification_utils.mod_registries.Registerer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

import static net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry.REGISTRY_KEY;

public class BrewersDelight implements ModInitializer {
	public static final String MOD_ID = "brewers_delight";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);


	public static final Item ALCOHOLIC_DRINK = REGISTERER.ITEMS.register(
			"alcoholic_drink",
			new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE),
			AlcoholicDrink::new
			);
	public static final Item MASH = REGISTERER.ITEMS.register(
			"mash",
			new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE),
			Mash::new
	);
	public static final Keg KEG = REGISTERER.BLOCKS.register(
			"keg",
			Keg::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.OAK_TAN)
					.strength(2.5F)
					.sounds(BlockSoundGroup.WOOD)
					.burnable()
					.nonOpaque()
					.ticksRandomly()
	);
	public static final Distiller DISTILLER = REGISTERER.BLOCKS.register(
			"distiller",
			Distiller::new,
			AbstractBlock.Settings.create()
					.mapColor(Blocks.COPPER_BLOCK.getDefaultMapColor())
					.strength(.5F)
					.pistonBehavior(PistonBehavior.DESTROY)
					.sounds(BlockSoundGroup.COPPER)
	);
	public static final CocktailShaker COCKTAIL_SHAKER = REGISTERER.BLOCKS.register(
			"cocktail_shaker",
			CocktailShaker::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.nonOpaque()
	);
	public static final AlcoholicDrinkBlock ALCOHOLIC_DRINK_BLOCK = REGISTERER.BLOCKS.register(
			"alcoholic_drink_block",
			AlcoholicDrinkBlock::new,
			AbstractBlock.Settings.create()
					.nonOpaque()
					.noCollision()
					.noBlockBreakParticles()
					.sounds(BlockSoundGroup.GLASS)
	);
	public static final AlcoholCupBlock ALCOHOL_CUP_BLOCK = REGISTERER.BLOCKS.register(
			"alcohol_cup_block",
			AlcoholCupBlock::new,
			AbstractBlock.Settings.create()
					.noCollision()
					.nonOpaque()
					.noBlockBreakParticles()
					.sounds(BlockSoundGroup.GLASS)
	);
	public static final CocktailShakerItem COCKTAIL_SHAKER_ITEM = REGISTERER.ITEMS.register(
			"cocktail_shaker",
			CocktailShakerItem::new,
			new Item.Settings().useBlockPrefixedTranslationKey()
	);

	public static final BlockEntityType<KegBlockEntity> KEG_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"keg",
			FabricBlockEntityTypeBuilder.create(KegBlockEntity::new,KEG)
	);
	public static final BlockEntityType<DistillerBlockEntity> DISTILLER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"distiller",
			FabricBlockEntityTypeBuilder.create(DistillerBlockEntity::new,DISTILLER)
	);
	public static final BlockEntityType<AlcoholicDrinkBlockEntity> ALCOHOL_DRINK_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"alcoholic_drink",
			FabricBlockEntityTypeBuilder.create(AlcoholicDrinkBlockEntity::new,ALCOHOLIC_DRINK_BLOCK)
	);
	public static final BlockEntityType<AlcoholCupBlockEntity> CUP_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cup_block_entity",
			FabricBlockEntityTypeBuilder.create(AlcoholCupBlockEntity::new, ALCOHOL_CUP_BLOCK)
	);
	public static final BlockEntityType<CocktailShakerBlockEntity> COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cocktail_shaker",
			FabricBlockEntityTypeBuilder.create(CocktailShakerBlockEntity::new, COCKTAIL_SHAKER)
	);

	public static final Item SLUDGE = REGISTERER.ITEMS.register("sludge", new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE));
	public static final AlcoholCupItem CUP_ITEM = REGISTERER.ITEMS.register(
			"alcohol_cup_item",
			new Item.Settings().maxCount(16),
			AlcoholCupItem::new
	);
	public static final ItemGroup MASHES = REGISTERER.ITEM_GROUPS.register(
			"mashes",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(SLUDGE))
					.displayName(Text.translatable("itemgroup.brewing.mashes"))
					.entries(((displayContext, entries) ->
					{
					}))
	);
	private static Registry<AlcoholicDrinkData> getRegistry(){
		return getRegistryManager().getOrThrow(REGISTRY_KEY);
	}

	public static final ItemGroup ALCOHOLS = REGISTERER.ITEM_GROUPS.register(
			"alcohols",
			FabricItemGroup.builder()
					.icon(() -> getRegistry().get(BrewingAlcoholicDrinkDataProvider.CHORUS_CIDER).toItem())
					.displayName(Text.translatable("itemgroup.brewers_delight.alcohols"))
					.entries(((displayContext, entries) -> {
							entries.add(KEG);
							entries.add(DISTILLER);
							entries.add(COCKTAIL_SHAKER_ITEM);
						Arrays.stream(AlcoholCup.values()).map(AlcoholCup::asItem).forEach(entries::add);
						DataOrderingTreeNodeKt.registerAllDrinks(displayContext,entries);
					}
					))
	);
	public static final EntityType<PestilenceEffect.PestilenceCloudEntity> PESTILENCE_CLOUD = REGISTERER.ENTITY_TYPES.register(
			"pestilence_cloud",
			EntityType.Builder.<PestilenceEffect.PestilenceCloudEntity>create(PestilenceEffect.PestilenceCloudEntity::new, SpawnGroup.MISC)
	);
	public static DynamicRegistryManager registryManager = null;
	public static DynamicRegistryManager getRegistryManager(){
		if(registryManager == null){

			if(MinecraftClient.getInstance().world != null){
				registryManager = MinecraftClient.getInstance().world.getRegistryManager();
			} else if(MinecraftClient.getInstance().getServer() != null) {
				registryManager = MinecraftClient.getInstance().getServer().getRegistryManager();
			}

		}
		return registryManager;
	}
	@Override
	public void onInitialize() {
		Registerer.registerBlockItem(KEG);
		Registerer.registerBlockItem(DISTILLER);
		Item.BLOCK_ITEMS.put(COCKTAIL_SHAKER,COCKTAIL_SHAKER_ITEM);
		AlcoholCup.init();
		AlcoholicDrinkData.init();
		DynamicRegistries.registerSynced(REGISTRY_KEY, AlcoholicDrinkData.CODEC.codec());

		AlcoholDynamicRegistry.initialize();
		ScreenHandlers.initialize();
		ModStatusEffects.initialize();
		ModRecipeSerializers.initialize();
		ModRecipeTypes.initialize();
		AlcoholConsumeEffect.initialize();
		AlcoholHalfEffect.initialize();
		AlcoholicDrinkIngredient.initialize();
		ModRecipeCategoriesKt.init();
		AlcoholCupItem.init();
		MashIngredient.initialize();
		CocktailShakerBlockEntity.init();

		TooltipComponentCallback.EVENT.register((data) -> {
			if (data instanceof AlcoholTooltipData tooltipData) return AlcoholTooltipComponent.of(tooltipData.texts());
			if (data instanceof CocktailShakerTooltipData tooltipData) return AlcoholTooltipComponent.of(tooltipData.getTexts());
			return null;
		});

	}
}