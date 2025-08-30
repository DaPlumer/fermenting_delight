package net.daplumer.brewers_delight.initializers;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCupItem;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.cocktail_shaker.CocktailShakerItem;
import net.daplumer.brewers_delight.mashes.Mash;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public interface BrewersDelightItems {
	static void initialize(){}
	CocktailShakerItem COCKTAIL_SHAKER = BrewersDelight.REGISTERER.ITEMS.register(
			"cocktail_shaker",
			CocktailShakerItem::new,
			new Item.Settings()
					.useBlockPrefixedTranslationKey()
	);
	Item ALCOHOL_MASH = BrewersDelight.REGISTERER.ITEMS.register(
			"mash",
			new Item.Settings().maxCount(16).recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE),
			Mash::new
	);
	AlcoholCupItem ALCOHOL_CUP = BrewersDelight.REGISTERER.ITEMS.register(
			"alcohol_cup_item",
			new Item.Settings()
					.useCooldown(.25F),
			AlcoholCupItem::new
	);
	Item ALCOHOL_DRINK = BrewersDelight.REGISTERER.ITEMS.register(
			"alcoholic_drink",
			new Item.Settings()
					.maxCount(16),
			AlcoholicDrink::new
	);
}
