package net.daplumer.brewing.datagen.tools;

import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.data.tag.TagProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagBuilder;
import net.minecraft.registry.tag.TagEntry;
import net.minecraft.registry.tag.TagFile;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class AlcoholTagBuilder extends FabricTagProvider<AlcoholicDrinkData> {
    protected final AlcoholicDrinkCollection collection;
    /**
     * Constructs a new {@link FabricTagProvider} with the default computed path.
     *
     * <p>Common implementations of this class are provided.
     *
     * @param output           the {@link FabricDataOutput} instance
     * @param registriesFuture the backing registry for the tag type
     */
    public AlcoholTagBuilder(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
        super(output, AlcoholDynamicRegistry.REGISTRY_KEY, registriesFuture);
		this.collection = collection;
	}
	@SafeVarargs
	protected final void addTags(TagKey<AlcoholicDrinkData> tag, TagKey<AlcoholicDrinkData>... added){
        TagBuilder builder = getTagBuilder(tag);
        Arrays.stream(added).map(TagKey::id).forEach(builder::addTag);
    }
    protected void addEntries(TagKey<AlcoholicDrinkData> tag, Identifier... added){
        TagBuilder builder = getTagBuilder(tag);
        Arrays.stream(added).forEach(builder::addOptional); // I'd need to write a very ugly mixin to make the function add instead of addOptional
    }

}
