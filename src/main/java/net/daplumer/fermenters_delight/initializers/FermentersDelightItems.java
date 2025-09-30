package net.daplumer.fermenters_delight.initializers;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCupItem;
import net.daplumer.fermenters_delight.blocks.pepper.PepperFlakesItem;
import net.daplumer.fermenters_delight.cocktail_shaker.CocktailShakerItem;
import net.daplumer.fermenters_delight.datagen.tools.Time;
import net.daplumer.fermenters_delight.mashes.Mash;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.UseRemainderComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import vectorwing.farmersdelight.common.item.component.consumable.HealConsumeEffect;
import vectorwing.farmersdelight.common.registry.ModEffects;

public interface FermentersDelightItems {
	Item SLUDGE = FermentersDelight.REGISTERER.ITEMS.register("sludge", new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE));

	static void initialize(){}
	CocktailShakerItem COCKTAIL_SHAKER = FermentersDelight.REGISTERER.ITEMS.register(
			"cocktail_shaker",
			CocktailShakerItem::new,
			new Item.Settings()
					.useBlockPrefixedTranslationKey()
	);
	Item ALCOHOL_MASH = FermentersDelight.REGISTERER.ITEMS.register(
			"mash",
			new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE),
			Mash::new
	);
	AlcoholCupItem ALCOHOL_CUP = FermentersDelight.REGISTERER.ITEMS.register(
			"alcohol_cup_item",
			new Item.Settings()
					.useCooldown(.25F),
			AlcoholCupItem::new
	);
	Item ALCOHOL_DRINK = FermentersDelight.REGISTERER.ITEMS.register(
			"alcoholic_drink",
			new Item.Settings()
					.maxCount(16),
			AlcoholicDrink::new
	);
	KimchiItem KIMCHI = FermentersDelight.REGISTERER.ITEMS.register(
		"kimchi",
		new Item.Settings()
			.food(new FoodComponent.Builder().nutrition(4).saturationModifier(2F).build())
			.maxCount(16)
			.component(DataComponentTypes.USE_REMAINDER, new UseRemainderComponent(AlcoholCup.MASON_JAR.asItem())),
			KimchiItem::new
		);
	KimchiItem UNFERMENTED_KIMCHI = FermentersDelight.REGISTERER.ITEMS.register(
		"geotjeon",
		new Item.Settings()
			.food(new FoodComponent.Builder().nutrition(3).saturationModifier(1.5F).build())
			.maxCount(16)
			.component(DataComponentTypes.USE_REMAINDER, new UseRemainderComponent(AlcoholCup.MASON_JAR.asItem())),
		KimchiItem::new
	);
	Item SALT = FermentersDelight.REGISTERER.ITEMS.register("salt");
	class KimchiItem extends Item{

		public KimchiItem(Settings settings) {
			super(settings);
		}

		@Override
		public ItemStack getRecipeRemainder(ItemStack stack) {
			return AlcoholCup.MASON_JAR.asItem();
		}
	}
	Item CHILI_PEPPER = FermentersDelight.REGISTERER.ITEMS.register(
		"chili_pepper",
		new Item.Settings().food(new FoodComponent.Builder().nutrition(1).saturationModifier(.5F).build())
	);
	PepperFlakesItem CHILI_FLAKES = FermentersDelight.REGISTERER.ITEMS.register("chili_flakes", PepperFlakesItem::new);
	Item RICE_CURRY = FermentersDelight.REGISTERER.ITEMS.register(
		"rice_curry",
		new Item.Settings()
			.food(
				new FoodComponent.Builder()
					.nutrition(5)
					.saturationModifier(10F)
					.build(),
				ConsumableComponent.builder()
					.consumeEffect(new ApplyEffectsConsumeEffect(new StatusEffectInstance(ModEffects.COMFORT, Time.MINUTE * 3 +Time.SECOND * 30)))
					.build()
			)
			.recipeRemainder(Items.BOWL)
			.useRemainder(Items.BOWL)
			.maxCount(16)
		);
	Item KIMCHI_SSAMBAP = FermentersDelight.REGISTERER.ITEMS.register(
		"kimchi_ssambap",
		new Item.Settings()
			.food(
				new FoodComponent.Builder()
					.nutrition(4)
					.saturationModifier(3.5F)
					.build(),
				ConsumableComponent.builder()
					.consumeSeconds(.6F)
					.consumeEffect(new HealConsumeEffect(1.5F))
					.build()
			)
	);
}
