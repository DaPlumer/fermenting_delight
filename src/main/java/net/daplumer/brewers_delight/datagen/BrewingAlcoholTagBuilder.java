package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.datagen.tools.AlcoholTagBuilder;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider.*;

public class BrewingAlcoholTagBuilder extends AlcoholTagBuilder {
    /**
     * Constructs a new {@link FabricTagProvider} with the default computed path.
     *
     * <p>Common implementations of this class are provided.
     *
     * @param output           the {@link FabricDataOutput} instance
     * @param registriesFuture the backing registry for the tag type
     */
    public BrewingAlcoholTagBuilder(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
        super(output, registriesFuture, collection);
    }

    /**
     * Implement this method and then use {@link FabricTagProvider#builder} to get and register new tag builders.
     *
     * @param wrapperLookup
     */
    public static TagKey<AlcoholicDrinkData> tagKey(Identifier id){
        return TagKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id);
    }
    public static TagKey<AlcoholicDrinkData> tagKey(String id){
        return tagKey(Identifier.of(BrewersDelight.MOD_ID, id));
    }
    public static final TagKey<AlcoholicDrinkData> VIRGIN_DRINKS = tagKey("virgin_drinks");
    public static final TagKey<AlcoholicDrinkData> ALCOHOLIC_DRINKS = tagKey("alcoholic_drinks");

    public static final TagKey<AlcoholicDrinkData> WINES = tagKey("wine");
    public static final TagKey<AlcoholicDrinkData> WHISKIES = tagKey("whiskey");
    public static final TagKey<AlcoholicDrinkData> RUMS = tagKey("rum");
    public static final TagKey<AlcoholicDrinkData> VODKAS = tagKey("vodka");
    public static final TagKey<AlcoholicDrinkData> BEERS = tagKey("beer");
    public static final TagKey<AlcoholicDrinkData> EAU_DIE_VIES = tagKey("eau_die_vie");
    public static final TagKey<AlcoholicDrinkData> MEADS = tagKey("mead");

    public static final TagKey<AlcoholicDrinkData> HARD_CIDER = tagKey("hard_cider");
    public static final TagKey<AlcoholicDrinkData> VIRGIN_CIDER = tagKey("virgin_cider");
     public static final TagKey<AlcoholicDrinkData> ANY_CIDER = tagKey("any_cider");
    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        addTags(VIRGIN_DRINKS, VIRGIN_CIDER);
        addTags(ALCOHOLIC_DRINKS, WINES, WHISKIES, RUMS, VODKAS, BEERS, EAU_DIE_VIES, MEADS, HARD_CIDER);
        addTags(ANY_CIDER, VIRGIN_CIDER, HARD_CIDER);

        addEntries(HARD_CIDER, hard(APPLE_CIDER), hard(CHORUS_CIDER), hard(GOLDEN_CIDER), hard(SCULK_CIDER));
        addEntries(VIRGIN_CIDER, CHORUS_CIDER, GOLDEN_CIDER, SCULK_CIDER);

        addEntries(WINES, GLOW_BERRY_WINE, CHORUS_WINE, SWEET_BERRY_WINE, MELON_WINE);
        addEntries(WHISKIES, WHISKEY, WARPED_WHISKEY);
        addEntries(RUMS, RUM);
        addEntries(VODKAS, VODKA);
        addEntries(BEERS, BEER);
        addEntries(EAU_DIE_VIES, EAU_DIE_VIE);
        addEntries(MEADS, MEAD);
    }
}
