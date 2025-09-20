package net.daplumer.brewers_delight.mashes;

import net.daplumer.brewers_delight.BrewersDelight;
import net.minecraft.util.Identifier;

public interface Mashes {
	static Identifier fermented(Identifier mash){return mash.withPrefixedPath("fermented_");}
	static Identifier of(String id){return Identifier.of(BrewersDelight.MOD_ID, id);}
	Identifier MOSS_MASH = of("moss_mash");
	Identifier KELP_MASH = of("kelp_mash");
	Identifier WHISKEY_MASH = of("whiskey_mash");
	Identifier VODKA_MASH = of("vodka_mash");
	Identifier RUM_MASH = of("rum_mash");
	Identifier RICE_MASH = of("rice_mash");
	Identifier WARPED_MASH = of("warped_mash");//warped whiskey
	Identifier CORAL_MASH = of("coral_mash");//spirit of the coral
	Identifier BEER_MASH = of("beer_mash");
	Identifier PINE_MASH = of("pine_mash");
	Identifier MOREL_MASH = of("morel_mash");
	Identifier UNFERMENTED_KIMCHI = of("geotjeon");


}
