package net.daplumer.brewing;

import net.daplumer.brewing.alcohol.AlcoholSet;
import net.daplumer.brewing.alcohol.DistillationMethod;
import net.daplumer.brewing.blocks.BrewingPot;
import net.daplumer.brewing.blocks.Distiller;
import net.daplumer.brewing.blocks.Keg;
import net.daplumer.brewing.blocks.ScreenHandlers;
import net.daplumer.brewing.blocks.block_entities.DistillerBlockEntity;
import net.daplumer.brewing.blocks.block_entities.KegBlockEntity;
import net.daplumer.brewing.blocks.screens.DistillerScreen;
import net.daplumer.brewing.blocks.screens.KegScreen;
import net.daplumer.brewing.blocks.screens.KegScreenHandler;
import net.daplumer.brewing.effects.Effects;
import net.daplumer.brewing.items.FermentedMash;
import net.daplumer.brewing.items.Mash;
import net.daplumer.data_modification_utils.mod_registries.Registerer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Brewing implements ModInitializer {
	public static final String MOD_ID = "brewing";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);



	public static final AlcoholSet MONSTER = AlcoholSet.of(Items.ROTTEN_FLESH, DistillationMethod.NONE,1);
	public static final AlcoholSet BEER = AlcoholSet.of(Items.WHEAT, DistillationMethod.NONE, 2);
	public static final AlcoholSet VODKA = AlcoholSet.of(Items.POTATO, DistillationMethod.EVAPORATION,3);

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
						Mash.MASHES.stream().sorted().forEach(entries::add);
						Mash.MASHES.stream().sorted().map(Mash::getFermentedVersion).filter(FermentedMash::existsInGame).forEach(entries::add);
					}))
	);
	public static final ItemGroup ALCOHOLS = REGISTERER.ITEM_GROUPS.register(
			"alcohols",
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(BEER.mash().getFermentedVersion().getDistilledVersion()))
					.displayName(Text.translatable("itemgroup.brewing.alcohols"))
					.entries(((displayContext, entries) ->
						Mash.MASHES.stream().sorted().map(Mash::getFermentedVersion).map(FermentedMash::getDistilledVersion).forEach(entries::add)
					))
	);
	@Override
	public void onInitialize() {
		ScreenHandlers.initialize();
		LOGGER.info("Hello Fabric world!");
		Registerer.registerBlockItem(KEG);
		Registerer.registerBlockItem(BREWING_POT);
		Registerer.registerBlockItem(DISTILLER);
		ColorProviderRegistry.BLOCK.register(
				(state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getWaterColor(world, pos) : -1,Brewing.BREWING_POT);
		Effects.initialize();
		CompostingChanceRegistry.INSTANCE.add(SLUDGE, .65F);
		Mash.MASHES.forEach(val -> CompostingChanceRegistry.INSTANCE.add(val, .65F));





	}
}