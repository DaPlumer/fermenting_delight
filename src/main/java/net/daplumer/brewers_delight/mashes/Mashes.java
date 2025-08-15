package net.daplumer.brewers_delight.mashes;

import net.daplumer.brewers_delight.BrewersDelight;
import net.minecraft.util.Identifier;

public interface Mashes {
	static Identifier fermented(Identifier mash){return mash.withPrefixedPath("fermented_");}
	static Identifier of(String id){return Identifier.of(BrewersDelight.MOD_ID, id);}
	Identifier MOSS_MASH = of("moss_mash");
	Identifier KELP_MASH = of("kelp_mash");


}
