package net.daplumer.brewers_delight;

import net.daplumer.brewers_delight.alcohol.AlcoholTooltipComponent;
import net.daplumer.brewers_delight.alcohol.AlcoholTooltipData;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCupItem;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.brewers_delight.alcohol.effects.custom.PestilenceEffect;
import net.daplumer.brewers_delight.alcohol.ordering.DataOrderingTreeNodeKt;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.brewers_delight.blocks.ScreenHandlers;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholCupBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.custom.CocktailShakerBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.custom.DistillerBlockEntity;
import net.daplumer.brewers_delight.blocks.block_entities.custom.KegBlockEntity;
import net.daplumer.brewers_delight.cocktail_shaker.CocktailShakerTooltipData;
import net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.initializers.BrewersDelightItems;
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
import net.minecraft.SharedConstants;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.logging.Logger;

import static net.daplumer.brewers_delight.alcohol.serialization.AlcoholDynamicRegistry.REGISTRY_KEY;

public class BrewersDelight implements ModInitializer, BrewersDelightItems {
	public static final String MOD_ID = "brewers_delight";
	public static final Logger LOGGER = Logger.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);
	public static Identifier id(String path){return Identifier.of(MOD_ID, path);}

	public static final BlockEntityType<KegBlockEntity> KEG_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"keg",
			FabricBlockEntityTypeBuilder.create(KegBlockEntity::new, BrewersDelightBlocks.KEG)
	);
	public static final BlockEntityType<DistillerBlockEntity> DISTILLER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"distiller",
			FabricBlockEntityTypeBuilder.create(DistillerBlockEntity::new, BrewersDelightBlocks.DISTILLER)
	);
	public static final BlockEntityType<AlcoholicDrinkBlockEntity> ALCOHOL_DRINK_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"alcoholic_drink",
			FabricBlockEntityTypeBuilder.create(AlcoholicDrinkBlockEntity::new, BrewersDelightBlocks.ALCOHOL_DRINK)
	);
	public static final BlockEntityType<AlcoholCupBlockEntity> CUP_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cup_block_entity",
			FabricBlockEntityTypeBuilder.create(AlcoholCupBlockEntity::new, BrewersDelightBlocks.ALCOHOL_CUP)
	);
	public static final BlockEntityType<CocktailShakerBlockEntity> COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cocktail_shaker",
			FabricBlockEntityTypeBuilder.create(CocktailShakerBlockEntity::new, BrewersDelightBlocks.COCKTAIL_SHAKER)
	);

	public static final Item SLUDGE = REGISTERER.ITEMS.register("sludge", new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE));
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
					.icon(() -> AlcoholicDrinkDataSerialization.getData(BrewingAlcoholicDrinkDataProvider.CHORUS_CIDER).toItem())
					.displayName(Text.translatable("itemgroup.brewers_delight.alcohols"))
					.entries(((displayContext, entries) -> {
							entries.add(BrewersDelightBlocks.KEG);
							entries.add(BrewersDelightBlocks.DISTILLER);
							entries.add(BrewersDelightItems.COCKTAIL_SHAKER);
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

	public static Item getMASH() {
		return ALCOHOL_MASH;
	}

	public static AlcoholCupItem getCupItem() {
		return ALCOHOL_CUP;
	}

	@Override
	public void onInitialize() {
		Registerer.registerBlockItem(BrewersDelightBlocks.KEG);
		Registerer.registerBlockItem(BrewersDelightBlocks.DISTILLER);
		Item.BLOCK_ITEMS.put(BrewersDelightBlocks.COCKTAIL_SHAKER, BrewersDelightItems.COCKTAIL_SHAKER);
		AlcoholCup.init();
		AlcoholicDrinkData.init();
		DynamicRegistries.registerSynced(REGISTRY_KEY, AlcoholicDrinkData.CODEC.codec());

		//AlcoholDynamicRegistry.initialize();
		AlcoholicDrinkDataSerialization.initialize();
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
		SharedConstants.isDevelopment = true;
	}
	//TODO: figure out how to overwrite farmersdelight recipes
	//TODO: Cooking for blockheads integration
	//TODO: add villager jobs and job sites, the bartender and the distiller
	//TODO: fix keg & cocktail shaker quick move within inventory
	//TODO: make cocktail shaker toppings recipe property set (most possible entries in drinks will be used)
	//TODO: fix item stacking in pot recipes
	//TODO: remove in development
	//TODO: put honey in a bauble bottle
	//TODO: make warped whiskey scare hoglins instead
	//TODO: make getting drinks unlock cocktail recipes
	//TODO: make effect textures
}