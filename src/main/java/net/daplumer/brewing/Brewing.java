package net.daplumer.brewing;

import com.mojang.serialization.JsonOps;
import net.daplumer.brewing.alcohol.*;
import net.daplumer.brewing.alcohol.effects.DebugEffect;
import net.daplumer.brewing.alcohol.effects.LocalTeleportEffect;
import net.daplumer.brewing.blocks.*;
import net.daplumer.brewing.blocks.block_entities.DistillerBlockEntity;
import net.daplumer.brewing.blocks.block_entities.KegBlockEntity;
import net.daplumer.brewing.datagen.json.AlcoholicDrinkPairBuilder;
import net.daplumer.brewing.effects.Effects;
import net.daplumer.brewing.items.Mash;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.daplumer.brewing.recipe.CustomSerializer;
import net.daplumer.brewing.recipe.RecipeCategories;
import net.daplumer.brewing.recipe.RecipePropertySets;
import net.daplumer.data_modification_utils.mod_registries.Registerer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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

import java.util.HashSet;
import java.util.Hashtable;
import java.util.Map;
import java.util.Set;

public class Brewing implements ModInitializer {
	public static final String MOD_ID = "brewing";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);



	public static final AlcoholSet MONSTER = AlcoholSet.of(Items.ROTTEN_FLESH,1);
	public static final AlcoholSet BEER = AlcoholSet.of(Items.WHEAT, 2);
	public static final AlcoholSet VODKA = AlcoholSet.of(Items.POTATO,3);
	public static final Item DEBUG = REGISTERER.ITEMS.register("debug", new Item.Settings().food(FoodComponents.APPLE, ConsumableComponent.builder().consumeEffect(DebugEffect.INSTANCE).build()));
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

	public static final BrewingPot BREWING_POT = REGISTERER.BLOCKS.register(
			"brewing_pot",
			BrewingPot::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.requiresTool()
					.strength(2.0F)
					.nonOpaque()
	);
	public static final CocktailShaker COCKTAIL_SHAKER = REGISTERER.BLOCKS.register(
			"cocktail_shaker",
			CocktailShaker::new,
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.nonOpaque()
	);

	public static final BlockEntityType<KegBlockEntity> KEG_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"keg",
			FabricBlockEntityTypeBuilder.create(KegBlockEntity::new,KEG)
	);
	public static final BlockEntityType<DistillerBlockEntity> DISTILLER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"distiller",
			FabricBlockEntityTypeBuilder.create(DistillerBlockEntity::new,DISTILLER)
	);

	public static final Item SLUDGE = REGISTERER.ITEMS.register("sludge", new Item.Settings().maxCount(1).recipeRemainder(Items.GLASS_BOTTLE));
	public static final ItemGroup MASHES = REGISTERER.ITEM_GROUPS.register(
			"mashes",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(VODKA.mash()))
					.displayName(Text.translatable("itemgroup.brewing.mashes"))
					.entries(((displayContext, entries) ->
					{
					}))
	);
	public static final AlcoholicDrink ALCOHOLIC_DRINK = REGISTERER.ITEMS.register("alcoholic_drink",
			new Item.Settings()
					.maxCount(1)
					.recipeRemainder(Items.GLASS_BOTTLE)
					.useRemainder(Items.GLASS_BOTTLE),
			AlcoholicDrink::new
	);

	public static final ItemGroup ALCOHOLS = REGISTERER.ITEM_GROUPS.register(
			"alcohols",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(BEER.baseAlcohol()))
					.displayName(Text.translatable("itemgroup.brewing.alcohols"))
					.entries(((displayContext, entries) ->{}
					))
	);
	@Override
	public void onInitialize() {
		ScreenHandlers.initialize();
		LOGGER.info("Hello Fabric world!");
		Registerer.registerBlockItem(KEG);
		Registerer.registerBlockItem(BREWING_POT);
		Registerer.registerBlockItem(DISTILLER);
		Registerer.registerBlockItem(COCKTAIL_SHAKER);
		ColorProviderRegistry.BLOCK.register(
				(state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getWaterColor(world, pos) : -1,Brewing.BREWING_POT);
		Effects.initialize();
		CompostingChanceRegistry.INSTANCE.add(SLUDGE, .65F);
		Mash.MASHES.forEach(val -> CompostingChanceRegistry.INSTANCE.add(val, .65F));
		CustomSerializer.initialize();
		CustomRecipeTypes.initialize();
		RecipeCategories.initialize();
		RecipePropertySets.initialize();
		AlcoholDecodingKt.initialize();
		LocalTeleportEffect.initialize();
		AlcoholEffect.initialize();
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(
				new SimpleSynchronousResourceReloadListener() {
					@Override
					public Identifier getFabricId() {
						return Identifier.of(MOD_ID, "alcoholic_drinks");
					}

					@Override
					public void reload(ResourceManager manager) {
						for(AlcoholicDrinkData data : ALCOHOLIC_DRINK_DATA){
							data.disablePair();
						}
						ALCOHOLIC_DRINK_DATA.clear();

						for(Identifier id : manager.findResources("alcoholic_drinks", path -> path.toString().endsWith(".json")).keySet()) {
							try{
								Resource resource = manager.getResource(id).orElseThrow();
								AlcoholicDrinkData data = resource.getMetadata().decode(ALCOHOLIC_DRINK_DATA_SERIALIZER).orElseThrow();
								data.enableOrCreatePair();
								ALCOHOLIC_DRINK_DATA.add(data);
							} catch(Exception e) {
								LOGGER.error("Error occurred while loading resource json " + id.toString(), e);
							}

						}
					}
				}

		);
		//TODO: recipe book for cocktail recipe
		//TODO: make recipes for the keg and cocktail shaker
	}
	public static final ResourceMetadataSerializer<AlcoholicDrinkData> ALCOHOLIC_DRINK_DATA_SERIALIZER = new ResourceMetadataSerializer<>("alcohol", AlcoholDecodingKt.getCocktailDataCodec().codec());
	public static final HashSet<AlcoholicDrinkData> ALCOHOLIC_DRINK_DATA = new HashSet<>();
}