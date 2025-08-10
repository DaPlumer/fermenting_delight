package net.daplumer.brewing.datagen.tools;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.custom.StatusEffectEffect;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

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
        super(dataOutput, registriesFuture, DataOutput.OutputType.DATA_PACK, "brewing/alcohols",AlcoholicDrinkData.CODEC.codec() );
		this.collection = collection;
	}

    @Override
    protected void configure(BiConsumer<Identifier, AlcoholicDrinkData> provider, RegistryWrapper.WrapperLookup lookup) {
        registerDrinks();
        drinks.forEach(drink -> provider.accept(drink.id(),drink));
        collection.addEntries(drinks);
    }

    public abstract void registerDrinks();
    protected void register(Identifier identifier, AlcoholicDrinkBuilder builder){
        drinks.add(builder.build(identifier));
    }
    protected void registerVirgin(Identifier identifier, int nutrition, float saturation){
        register(identifier, AlcoholicDrinkBuilder.virgin().food(nutrition,saturation));
    }

    protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
        register(
                id,
                AlcoholicDrinkBuilder.of(
                        new AlcoholConsumeData(
                                5 * MINUTE,
                                StatusEffectEffect.of(instanceEffect),
                                StatusEffectEffect.of(hangoverEffect)
                        )
                ).saturation(.5F)
        );
    }

    protected void registerCider(Identifier baseId, AlcoholicDrinkBuilder builder){
        register(hard(baseId),builder);
        register(baseId,builder.virginVersion());
    }
    protected void registerCider(Identifier baseId,int nutrition, float saturation, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
        registerCider(baseId,AlcoholicDrinkBuilder.of(MINUTE * 5, StatusEffectEffect.of(instanceEffect), StatusEffectEffect.of(hangoverEffect)).food(nutrition,saturation));
    }
    protected void registerCockTail(Identifier id, AlcoholicDrinkBuilder builder){
        register(id, builder);
        register(virgin(id), builder.virginVersion());
    }
}
