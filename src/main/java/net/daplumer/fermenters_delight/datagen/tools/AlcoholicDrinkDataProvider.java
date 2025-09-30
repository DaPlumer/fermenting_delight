package net.daplumer.fermenters_delight.datagen.tools;

import com.google.common.collect.ImmutableList;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.fermenters_delight.alcohol.effects.custom.StatusEffectEffect;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholDynamicRegistry;
import net.daplumer.fermenters_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.fermenters_delight.datagen.tools.json.AlcoholicDrinkBuilder;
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

import static net.daplumer.fermenters_delight.datagen.FermentingAlcoholicDrinkDataProvider.APPLE_CIDER;
import static net.daplumer.fermenters_delight.datagen.FermentingAlcoholicDrinkDataProvider.MELON_WINE;

@SuppressWarnings({"SameParameterValue", "unused"})
abstract public class AlcoholicDrinkDataProvider extends FabricCodecDataProvider<AlcoholicDrinkDataSerialization.DataWithoutId> {
    private final List<AlcoholicDrinkData> drinks = new ArrayList<>();
    private final AlcoholicDrinkCollection collection;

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
        super(dataOutput, registriesFuture, DataOutput.OutputType.DATA_PACK, AlcoholDynamicRegistry.REGISTRY_KEY.getValue().getPath(),AlcoholicDrinkDataSerialization.DataWithoutId.CODEC.fieldOf("data").codec());
		this.collection = collection;
        registerDrinks();
	}

    @Override
    protected void configure(BiConsumer<Identifier, AlcoholicDrinkDataSerialization.DataWithoutId> provider, RegistryWrapper.WrapperLookup lookup) {
        drinks.forEach(drink -> {
            provider.accept(drink.id(),AlcoholicDrinkDataSerialization.DataWithoutId.fromData(drink));
            AlcoholicDrinkDataSerialization.putData(drink);
        });
        collection.addEntries(drinks);

    }

    public abstract void registerDrinks();
    protected void register(Identifier identifier, AlcoholicDrinkBuilder builder){
        collection.addEntry(builder.build(identifier));
        drinks.add(builder.build(identifier));
    }
    protected void registerVirgin(Identifier identifier, int nutrition, float saturation, AlcoholCup cup){
        register(identifier, AlcoholicDrinkBuilder.virgin(cup).food(nutrition,saturation));
    }

    protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect, AlcoholCup cup){
        registerWine(id, instanceEffect, hangoverEffect,5 * Time.MINUTE, cup);
    }
    protected void registerWineAndJuice(Identifier wineId, Identifier juiceId, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect, AlcoholCup cup){
        registerWineAndJuice(wineId, juiceId, instanceEffect, hangoverEffect, 5 * Time.MINUTE, cup);
    }
    protected void registerWineAndJuice(Identifier wineId, Identifier juiceId, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect, int duration, AlcoholCup cup){
        registerWine(wineId, instanceEffect, hangoverEffect, duration, cup);
        register(juiceId, AlcoholicDrinkBuilder.virgin(cup).modelId(wineId).goesBefore(wineId));
    }

    protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect, int duration, AlcoholCup cup){
        register(
                id,
                AlcoholicDrinkBuilder.of(
                        new AlcoholConsumeData(
                                duration,
                                StatusEffectEffect.of(instanceEffect),
                                StatusEffectEffect.of(hangoverEffect)
                        ),
                        cup
                ).saturation(.5F).goesAfter(MELON_WINE)
        );
    }

    protected void registerCider(Identifier baseId, AlcoholicDrinkBuilder builder){
        register(hard(baseId),builder.modelId(baseId).goesAfter(hard(APPLE_CIDER)));
        register(baseId,builder.virginVersion().goesBefore(hard(baseId)));
    }
    protected void registerCider(Identifier baseId,int nutrition, float saturation, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
        registerCider(baseId,AlcoholicDrinkBuilder.of(Time.MINUTE * 5, AlcoholCup.CIDER_CUP, StatusEffectEffect.of(instanceEffect), StatusEffectEffect.of(hangoverEffect)).food(nutrition,saturation));
    }
    protected void registerCockTail(Identifier id, AlcoholicDrinkBuilder builder){
        register(id, builder);
        register(virgin(id), builder.virginVersion().modelId(id).goesAfter(id));
    }
}
