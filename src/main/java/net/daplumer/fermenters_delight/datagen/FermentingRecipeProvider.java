package net.daplumer.fermenters_delight.datagen;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.fermenters_delight.alcohol.serialization.StackData;
import net.daplumer.fermenters_delight.datagen.tags.CommonTags;
import net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.fermenters_delight.datagen.tools.FermentingRecipeGenerator;
import net.daplumer.fermenters_delight.datagen.tools.json.CustomShapedRecipeJsonBuilder;
import net.daplumer.fermenters_delight.datagen.tools.json.LazyRecipeJsonBuilder;
import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType;
import net.daplumer.fermenters_delight.recipe.clone.LazyShapelessRecipe;
import net.daplumer.fermenters_delight.recipe.custom.FermentationRecipe;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.advancement.criterion.ImpossibleCriterion;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.potion.Potions;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;
import vectorwing.farmersdelight.data.recipe.CookingRecipes;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup.*;
import static net.daplumer.fermenters_delight.alcohol.serialization.StackData.alcohol;
import static net.daplumer.fermenters_delight.datagen.FermentingAlcoholicDrinkDataProvider.*;
import static net.daplumer.fermenters_delight.initializers.FermentersDelightItems.*;
import static net.daplumer.fermenters_delight.mashes.Mashes.*;
import static net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients.any;
import static net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients.components;
import static net.minecraft.item.Items.*;
import static vectorwing.farmersdelight.common.tag.CommonTags.*;

public class FermentingRecipeProvider extends FabricRecipeProvider {
	private final AlcoholicDrinkCollection collection;
	public FermentingRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(output, registriesFuture);
		this.collection = collection;
	}
	@Override
	protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
		return new FermentingRecipeGenerator(registryLookup, exporter, collection) {
			final Ingredient MILK = Ingredient.ofTag(items.getOrThrow(ConventionalItemTags.MILK_DRINKS));
			final Ingredient WATER = any(
				components(Ingredient.ofItem(POTION), ComponentChanges.builder().add(DataComponentTypes.POTION_CONTENTS, new PotionContentsComponent(Potions.WATER)).build()),
				tagItemIngredient(ConventionalItemTags.WATER_DRINKS)
			);
			final Ingredient HONEY = Ingredient.ofTag(items.getOrThrow(ConventionalItemTags.HONEY_DRINKS));
			final Ingredient CIDER = Ingredient.ofItem(ModItems.APPLE_CIDER.get());
			@Override
			public void generate() {
				createCrafting();
				createFermenting();
				createCooking();
				createCupCrafting();
				createCocktailStirring();
				CuttingBoardRecipeBuilder.cuttingRecipe(
					Ingredient.ofItem(FermentersDelightItems.CHILI_PEPPER),
					ingredientFromTag(TOOLS_KNIFE),
					FermentersDelightItems.CHILI_FLAKES,
					2)
					.criterion("get_chili", InventoryChangedCriterion.Conditions.items(FermentersDelightItems.CHILI_PEPPER))
					.offerTo(exporter, "chili_flakes");

			}
			private void createCrafting(){

				createShaped(RecipeCategory.MISC, FermentersDelightBlocks.DISTILLER)
						.criterion("get_fermented_mash", InventoryChangedCriterion.Conditions.items(FermentersDelightBlocks.KEG))
						.pattern("IN ")
						.pattern("P  ")
						.pattern("C B")
						.input('I', IRON_INGOT)
						.input('N', IRON_NUGGET)
						.input('P', GLASS_PANE)
						.input('C', COPPER_BLOCK)
						.input('B', BUCKET)
						.offerTo(exporter);
				createShaped(RecipeCategory.MISC, FermentersDelightBlocks.KEG)
						.criterion("get_barrel", InventoryChangedCriterion.Conditions.items(BARREL))
						.input('I', IRON_BARS)
						.input('B', BARREL)
						.pattern("B")
						.pattern("I")
						.offerTo(exporter);
				createShaped(RecipeCategory.TOOLS, FermentersDelightItems.COCKTAIL_SHAKER)
						.criterion("get_distiller", InventoryChangedCriterion.Conditions.items(FermentersDelightBlocks.KEG))
						.input('B', IRON_BARS)
						.input('N', IRON_NUGGET)
						.pattern("N")
						.pattern("B")
						.offerTo(exporter);
				ShapelessRecipeJsonBuilder.create(Registries.ITEM, RecipeCategory.BUILDING_BLOCKS, ModItems.ORGANIC_COMPOST.get(), 1)
						.input(DIRT)
						.input(ModItems.STRAW.get())
						.input(ModItems.STRAW.get())
						.input(FermentersDelightItems.SLUDGE)
						.input(FermentersDelightItems.SLUDGE)
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.input(ModItems.TREE_BARK.get())
						.criterion("has_sludge", InventoryChangedCriterion.Conditions.items(FermentersDelightItems.SLUDGE.asItem()))
						.criterion("has_straw", InventoryChangedCriterion.Conditions.items(ModItems.STRAW.get()))
						.group("fd_organic_compost")
						.offerTo(exporter, RegistryKey.of(RegistryKeys.RECIPE, Identifier.of(FermentersDelight.MOD_ID, "organic_compost_from_sludge")));
				offerJuice(CARROT_JUICE, CARROT);
				offerJuice(CHORUS_JUICE, CHORUS_FRUIT);
				offerJuice(GLOW_BERRY_JUICE, GLOW_BERRIES);
				offerJuice(SWEET_BERRY_JUICE, SWEET_BERRIES);
				createShapeless(RecipeCategory.BUILDING_BLOCKS, FermentersDelightBlocks.CHILI_CRATE)
					.criterion("get_chili", InventoryChangedCriterion.Conditions.items(ItemPredicate.Builder.create().tag(items, CommonTags.FOODS_CHILI)))
					.input(ingredientFromTag(CommonTags.FOODS_CHILI), 9)
					.offerTo(exporter);
				createShapeless(RecipeCategory.FOOD, FermentersDelightItems.CHILI_PEPPER, 9)
					.criterion("get_crate", InventoryChangedCriterion.Conditions.items(FermentersDelightBlocks.CHILI_CRATE))
					.input(FermentersDelightBlocks.CHILI_CRATE).offerTo(exporter);
				offer2x2CompactingRecipe(RecipeCategory.BUILDING_BLOCKS, FermentersDelightBlocks.SALT_BLOCK, SALT);
			}
			private void createFermenting(){
				offer(new FermentationRecipe("cider", Ingredient.ofItem(ModItems.APPLE_CIDER.get()), alcohol(hard(APPLE_CIDER)), RecipeCategoryType.FERMENTING.INSTANCE.getCiders()), hard(APPLE_CIDER));
				offerCiderFermenting(CHORUS_CIDER);
				offerCiderFermenting(GOLDEN_CIDER);
				offerCiderFermenting(SCULK_CIDER);
				offerCiderFermenting(HELLISH_CIDER);
				offerCiderFermenting(SQUID_INK_CIDER);

				offerWineFermenting(MELON_WINE,ModItems.MELON_JUICE.get());
				offerWineFermenting(CHORUS_WINE, CHORUS_JUICE);
				offerWineFermenting(GLOW_BERRY_WINE, GLOW_BERRY_JUICE);
				offerWineFermenting(SWEET_BERRY_WINE,SWEET_BERRY_JUICE);
				offerWineFermenting(CARROT_JUICE, EAU_DIE_VIE);

				offerMashFermenting(MOSS_MASH);
				offerMashFermenting(KELP_MASH);
				offerMashFermenting(WHISKEY_MASH);
				offerMashFermenting(VODKA_MASH);
				offerMashFermenting(RUM_MASH);
				offerMashFermenting(RICE_MASH);
				offerMashFermenting(WARPED_MASH);
				offerMashFermenting(CORAL_MASH);
				offerMashFermenting(PINE_MASH);

				offerFermentedMashDistilling(MOSS_MASH, CAVE_BREW);
				offerFermentedMashDistilling(KELP_MASH, SIRENS_KISS);
				offerFermentedMashDistilling(WHISKEY_MASH, WHISKEY);
				offerFermentedMashDistilling(VODKA_MASH, VODKA);
				offerFermentedMashDistilling(RUM_MASH, RUM);
				offerFermentedMashDistilling(RICE_MASH, SAKE);
				offerFermentedMashDistilling(WARPED_MASH, WARPED_WHISKEY);
				offerFermentedMashDistilling(CORAL_MASH, SPIRIT_OF_THE_CORAL);
				offerFermentedMashDistilling(PINE_MASH, ALPINE_ALCOHOL);

				offerMashToAlcoholFermenting(BEER_MASH, BEER);
				offerMashToAlcoholFermenting(MOREL_MASH, MUSHROOM_ALCOHOL);
				offer(new FermentationRecipe("", HONEY, alcohol(MEAD), RecipeCategoryType.FERMENTING.INSTANCE.getMisc()), MEAD);
				offer(new FermentationRecipe("", Ingredient.ofItem(UNFERMENTED_KIMCHI), StackData.stack(FermentersDelightItems.KIMCHI), RecipeCategoryType.FERMENTING.INSTANCE.getMisc()), FermentersDelight.id("kimchi_fermenting"));
			}
			private void createCooking(){


				offerCiderCooking(CHORUS_CIDER, CHORUS_FRUIT);
				offerCiderCooking(GOLDEN_CIDER, GLISTERING_MELON_SLICE);
				offerCiderCooking(SCULK_CIDER, SCULK);
				offerCiderCooking(HELLISH_CIDER, NETHER_WART);
				offerCiderCooking(SQUID_INK_CIDER, INK_SAC);

				forMashCooking(MOSS_MASH)
						.addIngredient(MOSS_BLOCK,2)
						.addIngredient(PALE_MOSS_BLOCK)
						.unlockedByAnyIngredient(MOSS_BLOCK, PALE_MOSS_BLOCK)
						.build(exporter, MOSS_MASH);

				forMashCooking(KELP_MASH)
						.addIngredient(KELP, 2)
						.addIngredient(DRIED_KELP)
						.unlockedByAnyIngredient(KELP, DRIED_KELP)
						.build(exporter, KELP_MASH);

				forMashCooking(WHISKEY_MASH)
						.addIngredient(WHEAT, 2)
						.unlockedByAnyIngredient(WHEAT)
						.build(exporter, WHISKEY_MASH);

				forMashCooking(VODKA_MASH)
						.addIngredient(POTATO, 3)
						.unlockedByAnyIngredient(POTATO)
						.build(exporter, VODKA_MASH);
				forMashCooking(RUM_MASH)
						.addIngredient(SUGAR_CANE, 2)
						.addIngredient(SUGAR)
						.unlockedByAnyIngredient(SUGAR, SUGAR_CANE)
						.build(exporter, RUM_MASH);

				forMashCooking(RICE_MASH)
						.addIngredient(ModItems.RICE_PANICLE.get(), 1)
						.addIngredient(ModItems.RICE.get(), 2)
						.unlockedByAnyIngredient(ModItems.RICE_PANICLE.get(), ModItems.RICE.get())
						.build(exporter, RICE_MASH);
				forMashCooking(WARPED_MASH)
						.addIngredient(WARPED_FUNGUS, 2)
						.addIngredient(NETHER_WART)
						.addIngredient(WARPED_WART_BLOCK)
						.unlockedByAnyIngredient(WARPED_FUNGUS, WARPED_WART_BLOCK)
						.build(exporter, WARPED_MASH);
				forMashCooking(CORAL_MASH)
						.addIngredient(BRAIN_CORAL_FAN)
						.addIngredient(BUBBLE_CORAL_FAN)
						.addIngredient(TUBE_CORAL_FAN)
						.unlockedByAnyIngredient(BRAIN_CORAL_FAN, BUBBLE_CORAL_FAN, TUBE_CORAL_FAN)
						.build(exporter, CORAL_MASH);
				forMashCooking(BEER_MASH, MUG)
						.addIngredient(Ingredient.ofTag(items.getOrThrow(ConventionalItemTags.SEEDS)), 4)
						.unlockedBy("get_seeds", InventoryChangedCriterion.Conditions.items(ItemPredicate.Builder.create().tag(items,ConventionalItemTags.SEEDS)))
						.build(exporter, BEER_MASH);

				forMashCooking(PINE_MASH)
						.addIngredient(SPRUCE_SAPLING, 2)
						.addIngredient(STICK)
						.addIngredient(SPRUCE_LEAVES)
						.unlockedByAnyIngredient(SPRUCE_SAPLING)
						.build(exporter, PINE_MASH);
				forMashCooking(MOREL_MASH, BAUBLE_BOTTLE)
						.addIngredient(RED_MUSHROOM)
						.unlockedByAnyIngredient(RED_MUSHROOM)
						.addIngredient(ModItems.RED_MUSHROOM_COLONY.get())
						.addIngredient(ConventionalItemTags.MUSHROOMS)
						.addIngredient(ConventionalItemTags.MUSHROOMS)
						.build(exporter, MOREL_MASH);
				cupped(StackData.stack(UNFERMENTED_KIMCHI), CookingRecipes.NORMAL_COOKING, CookingRecipes.MEDIUM_EXP, MASON_JAR)
					.addIngredient(FOODS_CABBAGE)
					.unlockedByAnyIngredient(CHILI_FLAKES)
					.addIngredient(ingredientFromTag(CommonTags.SALT))
					.addIngredient(ingredientFromTag(CommonTags.CHILI_FLAKES))
					.setRecipeBookCategory(CookingPotBookCategory.MISC)
					.build(exporter, FermentersDelight.id("kimchi"));
				CookingPotRecipeBuilder.cookingPotRecipe(items,FermentersDelightItems.SALT, 2, CookingRecipes.FAST_COOKING, CookingRecipes.SMALL_EXP)
					.unlockedByAnyIngredient(WATER_BUCKET)
					.setRecipeBookCategory(CookingPotBookCategory.MISC)
					.addIngredient(ConventionalItemTags.WATER_BUCKETS)
					.build(exporter, FermentersDelight.id("salt"));
				CookingPotRecipeBuilder.cookingPotRecipe(items,RICE_CURRY, 1, CookingRecipes.NORMAL_COOKING, CookingRecipes.MEDIUM_EXP, BOWL)
					.unlockedByAnyIngredient(CHILI_FLAKES)
					.setRecipeBookCategory(CookingPotBookCategory.MEALS)
					.addIngredient(FOODS_RAW_CHICKEN)
					.addIngredient(CROPS_RICE)
					.addIngredient(ModItems.TOMATO_SAUCE.get())
					.addIngredient(FOODS_ONION)
					.addIngredient(CommonTags.CHILI_FLAKES)
					.build(exporter, FermentersDelight.id("rice_curry"));


				CookingPotRecipeBuilder.cookingPotRecipe(items,KIMCHI_SSAMBAP, 8, CookingRecipes.NORMAL_COOKING, CookingRecipes.MEDIUM_EXP)
					.unlockedByAnyIngredient(KIMCHI)
					.setRecipeBookCategory(CookingPotBookCategory.MEALS)
					.addIngredient(ConventionalItemTags.RAW_MEAT_FOODS)
					.addIngredient(CommonTags.SALT)
					.addIngredient(CROPS_RICE)
					.addIngredient(CROPS_RICE)
					.addIngredient(FOODS_ONION)
					.addIngredient(KIMCHI)
					.build(exporter, FermentersDelight.id("kimchi_ssambap"));


			}
			private void createCupCrafting(){
				registerAlcoholCup(BAUBLE_BOTTLE, 4,
						" P ",
						"PBP",
						" P "
				);
				registerAlcoholCup(CIDER_CUP, 4,
						"PPP",
						"PBP",
						" P "
						);
				registerPanedAlcoholCup(CUP,4,
						"P P",
						" P ");
				registerAlcoholCup(LARGE_BOTTLE,4,
						" P ",
						"B B",
						"BBB");
				registerPanedAlcoholCup(MARTINI_GLASS,4,
						"P P",
						" P ",
						" P ");
				registerAlcoholCup(MEDIUM_BOTTLE, 4,
						"P",
						"B",
						"B");
				registerAlcoholCup(SHAKE_GLASS, 4,
						"P P",
						" P ",
						"PBP");
				registerPanedAlcoholCup(SHOT_GLASS, 4, "P");
				registerPanedAlcoholCup(SMALL_BOTTLE,4,
						"P",
						"P");
				registerAlcoholCup(WINE_GLASS, 4,
						"PBP",
						" P ",
						" P ");
				registerAlcoholCup(MASON_JAR, 4,
						"P",
						"B");
				CustomShapedRecipeJsonBuilder.create(items, RecipeCategory.TOOLS, MUG.asItem().copyWithCount(4))
						.input('L', ConventionalItemTags.STRIPPED_LOGS)
						.pattern("L")
						.pattern("L")
						.criterion("get_stripped_log", InventoryChangedCriterion.Conditions.items(ItemPredicate.Builder.create().tag(items, ConventionalItemTags.STRIPPED_LOGS)))
						.offerTo(exporter, MUG.getModelId().toString());
			}
			private void createCocktailStirring(){
				pair(SHULKER_SHAKE, SNOWBALL)
						.alcoholicToppings(SHULKER_SHELL)
						.virginToppings(POPPED_CHORUS_FRUIT)
						.both(CHORUS_CIDER).both(MILK)
						.virgin(HONEY).virgin(CHORUS_JUICE)
						.alcoholic(MEAD, WARPED_WHISKEY)
						.build();

				pair(BREEZE_BLITZ, BREEZE_ROD, SNOWBALL)
						.both(MILK)
						.alcoholic(VODKA, SWEET_BERRY_WINE)
						.virgin(WATER).virgin(SWEET_BERRY_JUICE)
						.build();

				pair(LAVAFLOW, BLAZE_ROD, MAGMA_CREAM)
						.both(MILK)
						.alcoholic(VODKA, GLOW_BERRY_WINE)
						.virgin(WATER).virgin(GLOW_BERRY_JUICE)
						.build();

				pair(GUILDED_GLASS, GLISTERING_MELON_SLICE, NETHER_WART)
						.both(GOLDEN_CIDER)
						.alcoholic(hard(HELLISH_CIDER), WARPED_WHISKEY)
						.virgin(HELLISH_CIDER, GLOW_BERRY_JUICE)
						.build();

				pair(GHASTLY_GRACE, DRIED_GHAST)
						.both(HELLISH_CIDER)
						.alcoholic(WARPED_WHISKEY, CHORUS_WINE)
						.virgin(CHORUS_JUICE).virgin(CIDER)
						.build();

				pair(MACABRE_MIX_UP, ROTTEN_FLESH, SPIDER_EYE)
						.both(SWEET_BERRY_JUICE)
						.alcoholic(BEER, hard(APPLE_CIDER), MUSHROOM_ALCOHOL)
						.virgin(SCULK_CIDER).virgin(CIDER)
						.build();

				pair(CREEPY_COCKTAIL, GUNPOWDER)
						.both(MILK)
						.alcoholic(WHISKEY, SWEET_BERRY_WINE, VODKA, EAU_DIE_VIE)
						.virgin(SWEET_BERRY_JUICE, GLOW_BERRY_JUICE, CARROT_JUICE).virgin(WATER)
						.build();

				pair(OMINOUS_BREW, EMERALD)
						.both(MILK).both(GOLDEN_CIDER)
						.alcoholic(SAKE, WARPED_WHISKEY).alcoholic(OMINOUS_BOTTLE)
						.virgin(SWEET_BERRY_JUICE, CHORUS_JUICE)
						.build();

				pair(DRINK_WITH_DARKNESS, POINTED_DRIPSTONE, GLOW_BERRIES)
						.both(GLOW_BERRY_JUICE)
						.alcoholic(CAVE_BREW, MEAD, hard(SCULK_CIDER))
						.virgin(HONEY).virgin(SCULK_CIDER)
						.build();

				pair(BUZZY_BLITZ, HONEYCOMB)
						.both(MILK, HONEY)
						.alcoholic(MEAD, RUM)
						.virgin(HONEY).virgin(SWEET_BERRY_JUICE)
						.build();
				pair(PALE_GARDEN_PASTIME, RESIN_CLUMP)
						.both(SCULK_CIDER, GLOW_BERRY_JUICE)
						.alcoholic(CAVE_BREW, WHISKEY)
						.virgin(SWEET_BERRY_JUICE, CARROT_JUICE)
						.build();
				pair(DIMENSIONAL_DRINK, ENDER_EYE)
						.both(HELLISH_CIDER, CHORUS_JUICE, CHORUS_CIDER)
						.alcoholic(WARPED_WHISKEY, hard(HELLISH_CIDER), GLOW_BERRY_WINE)
						.virgin(MILK, CIDER, HONEY).build();
				pair(LUSH_LIQUOR, GLOW_BERRIES)
						.alcoholicToppings(SPORE_BLOSSOM)
						.both(GLOW_BERRY_JUICE).both(CIDER)
						.alcoholic(CAVE_BREW, WHISKEY)
						.virgin(SCULK_CIDER, SWEET_BERRY_JUICE).build();
				pair(SLIMEBALL_SLAM, SLIME_BALL)
						.both(GLOW_BERRY_JUICE)
						.both(MILK, MILK, MILK, WATER)
						.virgin(HONEY)
						.alcoholic(MEAD).build();
				pair(OCEANIC_ODYSSEY, BRAIN_CORAL_FAN)
						.alcoholicToppings(NAUTILUS_SHELL)
						.both(SQUID_INK_CIDER).both(WATER)
						.ciders(SQUID_INK_CIDER)
						.alcoholic(SIRENS_KISS)
						.virgin(WATER).build();
				pair(LUMBERJACKS_LIQUOR, ItemTags.LOGS)
						.both(CIDER)
						.alcoholic(RUM, MUSHROOM_ALCOHOL, ALPINE_ALCOHOL)
						.virgin(HONEY).virgin(GLOW_BERRY_JUICE, GOLDEN_CIDER)
					.build();

				pair(PRISMARINE_PINT, PRISMARINE_SHARD, PRISMARINE_CRYSTALS)
					.both(GOLDEN_CIDER).both(MILK)
					.virgin(SQUID_INK_CIDER).virgin(WATER)
					.alcoholic(hard(SQUID_INK_CIDER), SIRENS_KISS)
					.build();
				pair(LONG_FALL_BOOST, REDSTONE, IRON_NUGGET)
					.both(GOLDEN_CIDER, HELLISH_CIDER)
					.alcoholic(hard(CHORUS_CIDER), CHORUS_WINE)
					.virgin(CHORUS_CIDER, CARROT_JUICE)
					.build();
				pair(IMMORTAL_ELIXIR)
					.alcoholicToppings(TOTEM_OF_UNDYING, GOLD_INGOT)
					.virginToppings(EMERALD, GOLD_NUGGET)
					.both(GOLDEN_CIDER, SCULK_CIDER)
					.ciders(SCULK_CIDER, GOLDEN_CIDER, CHORUS_CIDER)
					.cocktails(DIMENSIONAL_DRINK)
					.build();
				pair(WARDENS_WHISK)
					.alcoholicToppings(SCULK_CATALYST, SCULK_SHRIEKER)
					.virginToppings(SCULK, SCULK_SENSOR)
					.both(CHORUS_CIDER, SCULK_CIDER, CHORUS_JUICE)
					.ciders(SCULK_CIDER, GOLDEN_CIDER)
					.build();
				pair(SPIDER_COCKTAIL, COBWEB, FERMENTED_SPIDER_EYE)
					.cocktails(MACABRE_MIX_UP)
					.both(MILK)
					.alcoholic(MUSHROOM_ALCOHOL, CAVE_BREW)
					.ciders(SCULK_CIDER)
					.virgin(HONEY, MILK)
					.build();
				pair(TURTLE_COCKTAIL, TURTLE_SCUTE, SEAGRASS)
					.alcoholic(SIRENS_KISS, SPIRIT_OF_THE_CORAL)
					.cocktails(OCEANIC_ODYSSEY)
					.both(WATER)
					.virgin(virgin(BUZZY_BLITZ), virgin(SLIMEBALL_SLAM))
					.build();
				pair(DRAGON_COCKTAIL, ENDER_EYE, FIREWORK_ROCKET)
					.cocktails(DIMENSIONAL_DRINK, SHULKER_SHAKE, WARDENS_WHISK)
					.ciders(SCULK_CIDER, CHORUS_CIDER)
					.virgin(CHORUS_JUICE)
					.alcoholic(CHORUS_WINE)
					.build();
				pair(BARBARIANS_RAGE, FIRE_CHARGE)
					.virginToppings(WOODEN_AXE)
					.alcoholicToppings(IRON_AXE)
					.cocktails(SPICY_SHOT, PALE_GARDEN_PASTIME, LAVAFLOW, LUMBERJACKS_LIQUOR)
					.ciders(SCULK_CIDER)
					.virgin(MILK)
					.alcoholic(MUSHROOM_ALCOHOL)
					.build();
				pair(SPICY_SHOT, CHILI_PEPPER, CHILI_FLAKES)
					.ciders(HELLISH_CIDER)
					.virgin(HELLISH_CIDER, SWEET_BERRY_JUICE)
					.alcoholic(VODKA, SWEET_BERRY_WINE)
					.build();
				alcoholicDrink(FermentersDelight.id("femboy_juice"),WHITE_WOOL)
					.drinks(AlcoholicDrinkData.EMPTY.id())
					.offerTo(exporter);
			}
		};
	}

	@Override
	public String getName() {
		return "FermentingFermentingRecipeProvider";
	}
}
