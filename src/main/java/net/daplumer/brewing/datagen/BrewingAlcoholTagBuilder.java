package net.daplumer.brewing.datagen;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.datagen.tools.AlcoholTagBuilder;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkCollection;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewing.datagen.BrewingAlcoholicDrinkDataProvider.*;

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
        return tagKey(Identifier.of(Brewing.MOD_ID, id));
    }
    public static final TagKey<AlcoholicDrinkData> VIRGIN_DRINKS = tagKey("virgin_drinks");
    public static final TagKey<AlcoholicDrinkData> ALCOHOLIC_DRINKS = tagKey("alcoholic_drinks");

    public static final TagKey<AlcoholicDrinkData> WINE = tagKey("wine");
    public static final TagKey<AlcoholicDrinkData> WHISKEY_TAG = tagKey("whiskey");
    public static final TagKey<AlcoholicDrinkData> RUM_TAG = tagKey("rum");
    public static final TagKey<AlcoholicDrinkData> VODKA_TAG = tagKey("vodka");
    public static final TagKey<AlcoholicDrinkData> BEER_TAG = tagKey("beer");
    public static final TagKey<AlcoholicDrinkData> EAU_DIE_VIE_TAG = tagKey("eau_die_vie");
    public static final TagKey<AlcoholicDrinkData> MEAD_TAG = tagKey("mead");

    public static final TagKey<AlcoholicDrinkData> HARD_CIDER = tagKey("hard_cider");
    public static final TagKey<AlcoholicDrinkData> VIRGIN_CIDER = tagKey("virgin_cider");
     public static final TagKey<AlcoholicDrinkData> ANY_CIDER = tagKey("any_cider");
    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        addTags(VIRGIN_DRINKS, VIRGIN_CIDER);
        addTags(ALCOHOLIC_DRINKS, WINE, WHISKEY_TAG, RUM_TAG, VODKA_TAG, BEER_TAG, EAU_DIE_VIE_TAG, MEAD_TAG);
        addTags(ANY_CIDER, VIRGIN_CIDER, HARD_CIDER);

        addEntries(HARD_CIDER, hard(APPLE_CIDER), hard(CHORUS_CIDER), hard(GOLDEN_CIDER), hard(SCULK_CIDER));
        addEntries(VIRGIN_CIDER, APPLE_CIDER, CHORUS_CIDER, GOLDEN_CIDER, SCULK_CIDER);

        addEntries(WINE, GLOWBERRY_WINE, CHORUS_WINE, SWEET_BERRY_WINE, MELON_WINE);
        addEntries(WHISKEY_TAG, WHISKEY, WARPED_WHISKEY);
        addEntries(RUM_TAG, RUM);
        addEntries(VODKA_TAG, VODKA);
        addEntries(BEER_TAG, BEER);
        addEntries(EAU_DIE_VIE_TAG, EAU_DIE_VIE);
        addEntries(MEAD_TAG, MEAD);
    }
}
