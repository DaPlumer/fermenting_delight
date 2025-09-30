package net.daplumer.fermenters_delight;

import com.mojang.blaze3d.systems.RenderSystem;
import net.daplumer.fermenters_delight.alcohol.AlcoholTooltipComponent;
import net.daplumer.fermenters_delight.alcohol.AlcoholTooltipData;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCupItem;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.fermenters_delight.alcohol.effects.custom.GameCrashEffect;
import net.daplumer.fermenters_delight.alcohol.effects.custom.PestilenceEffect;
import net.daplumer.fermenters_delight.alcohol.effects.custom.TrollEffect;
import net.daplumer.fermenters_delight.alcohol.ordering.DataOrderingTreeNodeKt;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.fermenters_delight.blocks.ScreenHandlers;
import net.daplumer.fermenters_delight.blocks.block_entities.AlcoholCupBlockEntity;
import net.daplumer.fermenters_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.CocktailShakerBlockEntity;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.DistillerBlockEntity;
import net.daplumer.fermenters_delight.blocks.block_entities.custom.KegBlockEntity;
import net.daplumer.fermenters_delight.cocktail_shaker.CocktailShakerTooltipData;
import net.daplumer.fermenters_delight.datagen.FermentingAlcoholicDrinkDataProvider;
import net.daplumer.fermenters_delight.effects.ModStatusEffects;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.daplumer.fermenters_delight.initializers.FermentersDelightWorldGen;
import net.daplumer.fermenters_delight.recipe.ModRecipeCategoriesKt;
import net.daplumer.fermenters_delight.recipe.ModRecipeSerializers;
import net.daplumer.fermenters_delight.recipe.ModRecipeTypes;
import net.daplumer.fermenters_delight.recipe.ingredient.AlcoholCupIngredient;
import net.daplumer.fermenters_delight.recipe.ingredient.AlcoholicDrinkIngredient;
import net.daplumer.fermenters_delight.recipe.ingredient.MashIngredient;
import net.daplumer.data_modification_utils.mod_registries.Registerer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.SharedConstants;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.Window;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Urls;
import net.minecraft.util.Util;
import net.minecraft.village.TradeOffers;
import java.util.Arrays;
import java.util.logging.Logger;

import static net.daplumer.fermenters_delight.alcohol.serialization.AlcoholDynamicRegistry.REGISTRY_KEY;
import static net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks.CHILI_CRATE;
import static net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks.SALT_BLOCK;

public class FermentersDelight implements ModInitializer, FermentersDelightItems {
	public static boolean trolled = false;
	public static boolean trolled1 = false;
	public static final String MOD_ID = "fermenters_delight";
	public static final Logger LOGGER = Logger.getLogger(MOD_ID);
	public static final Registerer REGISTERER = Registerer.of(MOD_ID);
	public static Identifier id(String path){return Identifier.of(MOD_ID, path);}

	public static final BlockEntityType<KegBlockEntity> KEG_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"keg",
			FabricBlockEntityTypeBuilder.create(KegBlockEntity::new, FermentersDelightBlocks.KEG)
	);
	public static final BlockEntityType<DistillerBlockEntity> DISTILLER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"distiller",
			FabricBlockEntityTypeBuilder.create(DistillerBlockEntity::new, FermentersDelightBlocks.DISTILLER)
	);
	public static final BlockEntityType<AlcoholicDrinkBlockEntity> ALCOHOL_DRINK_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"alcoholic_drink",
			FabricBlockEntityTypeBuilder.create(AlcoholicDrinkBlockEntity::new, FermentersDelightBlocks.ALCOHOL_DRINK)
	);
	public static final BlockEntityType<AlcoholCupBlockEntity> CUP_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cup_block_entity",
			FabricBlockEntityTypeBuilder.create(AlcoholCupBlockEntity::new, FermentersDelightBlocks.ALCOHOL_CUP)
	);
	public static final BlockEntityType<CocktailShakerBlockEntity> COCKTAIL_SHAKER_BLOCK_ENTITY_TYPE = REGISTERER.BLOCK_ENTITY_TYPES.register(
			"cocktail_shaker",
			FabricBlockEntityTypeBuilder.create(CocktailShakerBlockEntity::new, FermentersDelightBlocks.COCKTAIL_SHAKER)
	);
	public static final ItemGroup FERMENTERS_DELIGHT = REGISTERER.ITEM_GROUPS.register(
		"fermenters_delight",
		FabricItemGroup.builder()
			.icon(() -> FermentersDelightBlocks.KEG.asItem().getDefaultStack())
			.displayName(Text.translatable("itemgroup.fermenters_delight"))
			.entries((displayContext, entries) ->{
				entries.add(FermentersDelightBlocks.KEG);
				entries.add(FermentersDelightBlocks.DISTILLER);
				entries.add(COCKTAIL_SHAKER);
				Arrays.stream(AlcoholCup.values()).map(AlcoholCup::asItem).forEach(entries::add);
				entries.add(CHILI_CRATE);
				entries.add(SALT_BLOCK);
				entries.add(CHILI_PEPPER);
				entries.add(CHILI_FLAKES);
				entries.add(SALT);
				entries.add(UNFERMENTED_KIMCHI);
				entries.add(KIMCHI);
				entries.add(KIMCHI_SSAMBAP);
				entries.add(RICE_CURRY);
				DataOrderingTreeNodeKt.registerAllDrinks(displayContext,entries);

			})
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
		Registerer.registerBlockItem(FermentersDelightBlocks.KEG);
		Registerer.registerBlockItem(CHILI_CRATE);
		Registerer.registerBlockItem(SALT_BLOCK);

		Registerer.registerBlockItem(FermentersDelightBlocks.DISTILLER);
		Item.BLOCK_ITEMS.put(FermentersDelightBlocks.COCKTAIL_SHAKER, COCKTAIL_SHAKER);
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
		AlcoholCupIngredient.initialize();
		TooltipComponentCallback.EVENT.register((data) -> {
			if (data instanceof AlcoholTooltipData tooltipData) return AlcoholTooltipComponent.of(tooltipData.texts());
			if (data instanceof CocktailShakerTooltipData tooltipData) return AlcoholTooltipComponent.of(tooltipData.getTexts());
			return null;
		});
		SharedConstants.isDevelopment = true;
		TradeOfferHelper.registerWanderingTraderOffers(wanderingTraderOffersBuilder -> wanderingTraderOffersBuilder.addOffersToPool(
			TradeOfferHelper.WanderingTraderOffersBuilder.SELL_COMMON_ITEMS_POOL, new TradeOffers.SellItemFactory(CHILI_FLAKES, 3, 3, 1)

		));
		CompostingChanceRegistry.INSTANCE.add(CHILI_FLAKES, .1F);
		CompostingChanceRegistry.INSTANCE.add(CHILI_PEPPER, .5F);
 		PayloadTypeRegistry.playS2C().register(GameCrashEffect.TrollPayload.ID, GameCrashEffect.TrollPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(TrollEffect.TrollPayload.ID, TrollEffect.TrollPayload.CODEC);
		FermentersDelightWorldGen.initialize();
		ServerTickEvents.START_WORLD_TICK.register(FermentersDelight::troll);
		ClientTickEvents.START_CLIENT_TICK.register(FermentersDelight::troll);

	}
	public static void troll(Object ignored){
		if(trolled1) troll1();
		if(FermentersDelight.trolled) {
			MinecraftClient client = MinecraftClient.getInstance();
			Window window = client.getWindow();
			Mouse mouse = client.mouse;
			GameCrashEffect.MouseAccessor accessor = (GameCrashEffect.MouseAccessor) mouse;
			if (window.isFullscreen()) window.toggleFullscreen();
			mouse.unlockCursor();
			if (RenderSystem.isOnRenderThread()) {
				tick++;
				if (tick == 1) accessor.setNotClicking();
				accessor.setPos((window.getWidth() + Offset) * .1 + .9 * mouse.getX(), (Offset) * .1 + .9 * mouse.getY());
				if (tick == 2) client.openGameMenu(true);
			}
			if (Math.abs(mouse.getX() - (window.getWidth() + Offset)) < 25 && Math.abs(mouse.getY() - (Offset)) < 25)
				client.close();
		}
	}
	public static void troll1(){
		try {
		} catch (Exception e){
			e.printStackTrace();
		}

	}
	public static int tick = 0;
	public static final int Offset = -25;
	//TODO: REI NOW!!!
	//TODO: figure out how to overwrite farmersdelight recipes
	//TODO: fix distiller quick move within inventory
	//TODO: remove in development
	//TODO: put honey in a bauble bottle
	//TODO: make effect textures
}