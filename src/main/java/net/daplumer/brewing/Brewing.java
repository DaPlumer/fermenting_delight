package net.daplumer.brewing;

import com.mojang.serialization.JsonOps;
import net.daplumer.brewing.alcohol.*;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.brewing.blocks.*;
import net.daplumer.brewing.blocks.block_entities.CiderPressBlockEntity;
import net.daplumer.brewing.blocks.block_entities.DistillerBlockEntity;
import net.daplumer.brewing.blocks.block_entities.KegBlockEntity;
import net.daplumer.brewing.datagen.BrewingAlcoholicDrinkDataProvider;
import net.daplumer.brewing.effects.Effects;
import net.daplumer.brewing.items.Mash;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.daplumer.brewing.recipe.CustomSerializer;
import net.daplumer.brewing.recipe.RecipeCategories;
import net.daplumer.brewing.recipe.RecipePropertySets;
import net.daplumer.data_modification_utils.mod_registries.Registerer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.*;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.Difficulty;
import org.lwjgl.openal.ALC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class Brewing implements ModInitializer {
	public static final String MOD_ID = "brewing";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);


	public static final AlcoholicDrink ALCOHOLIC_DRINK = REGISTERER.ITEMS.register(
			"alcoholic_drink",
			new Item.Settings().maxCount(1).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE),
			AlcoholicDrink::new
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
	public static final Block CIDER_PRESS = REGISTERER.BLOCKS.register(
			"cider_press",
			AbstractBlock.Settings.create().lootTable(Optional.empty()),
			Block::new
	);

	public static final BlockEntityType<KegBlockEntity> KEG_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"keg",
			FabricBlockEntityTypeBuilder.create(KegBlockEntity::new,KEG)
	);
	public static final BlockEntityType<DistillerBlockEntity> DISTILLER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"distiller",
			FabricBlockEntityTypeBuilder.create(DistillerBlockEntity::new,DISTILLER)
	);
	public static final BlockEntityType<CiderPressBlockEntity> CIDER_PRESS_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cider_press",
			FabricBlockEntityTypeBuilder.create(CiderPressBlockEntity::new, CIDER_PRESS)
	);

	public static final Item SLUDGE = REGISTERER.ITEMS.register("sludge", new Item.Settings().maxCount(1).recipeRemainder(Items.GLASS_BOTTLE));
	public static final ItemGroup MASHES = REGISTERER.ITEM_GROUPS.register(
			"mashes",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(SLUDGE))
					.displayName(Text.translatable("itemgroup.brewing.mashes"))
					.entries(((displayContext, entries) ->
					{
					}))
	);

	public static final ItemGroup ALCOHOLS = REGISTERER.ITEM_GROUPS.register(
			"alcohols",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(SLUDGE))
					.displayName(Text.translatable("itemgroup.brewing.alcohols"))
					.entries(((displayContext, entries) ->{
						Registry<AlcoholicDrinkData> DRINKS = MinecraftClient.getInstance().world.getRegistryManager().getOrThrow(AlcoholDynamicRegistry.REGISTRY_KEY);
						entries.addAll(DRINKS.stream().map(AlcoholicDrink::ofData).toList());
					}
					))
	);
	@Override
	public void onInitialize() {
		ScreenHandlers.initialize();
		LOGGER.info("Hello Fabric world!");
		Registerer.registerBlockItem(KEG);
		Registerer.registerBlockItem(DISTILLER);
		Registerer.registerBlockItem(COCKTAIL_SHAKER);
		Registerer.registerBlockItem(CIDER_PRESS);
		Effects.initialize();
		CompostingChanceRegistry.INSTANCE.add(SLUDGE, .65F);
		Mash.MASHES.forEach(val -> CompostingChanceRegistry.INSTANCE.add(val, .65F));
		CustomSerializer.initialize();
		CustomRecipeTypes.initialize();
		RecipeCategories.initialize();
		RecipePropertySets.initialize();
		AlcoholConsumeEffect.initialize();
		AlcoholHalfEffect.initialize();
		AlcoholDynamicRegistry.initialize();
		AlcoholicDrinkIngredient.initialize();

		//TODO: recipe book for cocktail recipe
		//TODO: make recipes for the keg and cocktail shaker
	}
}