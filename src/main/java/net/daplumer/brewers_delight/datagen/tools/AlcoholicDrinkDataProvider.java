package net.daplumer.brewers_delight.datagen.tools;

import com.google.common.collect.ImmutableList;
import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewers_delight.alcohol.effects.custom.StatusEffectEffect;
import net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import static net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider.*;

abstract public class AlcoholicDrinkDataProvider extends FabricCodecDataProvider<AlcoholicDrinkData> {
    private final List<AlcoholicDrinkData> drinks = new ArrayList<>();
    private final AlcoholicDrinkCollection collection;

    public static final int SECOND = 20;
    public static final int MINUTE = SECOND * 60;
    public static final int MINECRAFT_DAY = MINUTE * 10;
    public static final int HOUR = MINUTE * 60;
    public static final int DAY = HOUR * 24;

    public static Identifier virgin(Identifier id){
        return id.withPrefixedPath("virgin_");
    }
    public static Identifier hard(Identifier id){
        return id.withPrefixedPath("hard_");
    }

    public ImmutableList<AlcoholicDrinkData> getDrinks(){
        return ImmutableList.copyOf(drinks);
    }
    protected AlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
        super(dataOutput, registriesFuture, DataOutput.OutputType.DATA_PACK, AlcoholDynamicRegistry.REGISTRY_KEY.getValue().toString().replace(':','/'),AlcoholicDrinkData.CODEC.codec() );
		this.collection = collection;
        registerDrinks();
	}

    @Override
    protected void configure(BiConsumer<Identifier, AlcoholicDrinkData> provider, RegistryWrapper.WrapperLookup lookup) {
        drinks.forEach(drink -> provider.accept(drink.id(),drink));
        collection.addEntries(drinks);
    }

    public abstract void registerDrinks();
    protected void register(Identifier identifier, AlcoholicDrinkBuilder builder){
        collection.addEntry(builder.build(identifier));
        drinks.add(builder.build(identifier));
    }
    protected void registerVirgin(Identifier identifier, int nutrition, float saturation){
        register(identifier, AlcoholicDrinkBuilder.virgin().food(nutrition,saturation));
    }

    protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
        registerWine(id, instanceEffect, hangoverEffect,5 * MINUTE);
    }

    protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect, int duration){
        register(
                id,
                AlcoholicDrinkBuilder.of(
                        new AlcoholConsumeData(
                                duration,
                                StatusEffectEffect.of(instanceEffect),
                                StatusEffectEffect.of(hangoverEffect)
                        )
                ).saturation(.5F).goesBefore(SWEET_BERRY_WINE)
        );
    }

    protected void registerCider(Identifier baseId, AlcoholicDrinkBuilder builder){
        if(builder.unordered()) builder.goesAfter((baseId));
        register(hard(baseId),builder.modelId(baseId));
        register(baseId,builder.virginVersion().goesBefore(CHORUS_CIDER));
    }
    protected void registerCider(Identifier baseId,int nutrition, float saturation, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
        registerCider(baseId,AlcoholicDrinkBuilder.of(MINUTE * 5, StatusEffectEffect.of(instanceEffect), StatusEffectEffect.of(hangoverEffect)).food(nutrition,saturation));
    }
    protected void registerCockTail(Identifier id, AlcoholicDrinkBuilder builder){
        if(builder.unordered()) builder.goesBefore((GUILDED_GLASS));
        register(id, builder);
        register(virgin(id), builder.virginVersion().modelId(id).goesAfter(id));
    }
}
