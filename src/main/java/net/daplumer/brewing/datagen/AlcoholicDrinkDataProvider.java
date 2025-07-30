package net.daplumer.brewing.datagen;

import com.mojang.serialization.Codec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholDecodingKt;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.AlcoholicDrinkPair;
import net.daplumer.brewing.datagen.json.AlcoholicDrinkPairBuilder;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

abstract public class AlcoholicDrinkDataProvider extends FabricCodecDataProvider<AlcoholicDrinkData> {

    public AlcoholicDrinkDataProvider(FabricDataOutput dataOutput,CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(dataOutput, registriesFuture, DataOutput.OutputType.DATA_PACK, "alcoholic_drinks", AlcoholDecodingKt.getCocktailDataCodec().codec());
    }

    /**
     * Implement this method to register entries to generate using a {@link RegistryWrapper.WrapperLookup}.
     *
     * @param provider A consumer that accepts an {@link Identifier} and a value to register.
     * @param lookup   A lookup for registries.
     */
    @Override
    protected void configure(BiConsumer<Identifier, AlcoholicDrinkData> provider, RegistryWrapper.WrapperLookup lookup) {
        for(AlcoholicDrinkPairBuilder data : getDrinksToRegister()){
            register(provider,data.toAlcoholData());
        }
    }
    abstract AlcoholicDrinkPairBuilder[] getDrinksToRegister();
    void register(BiConsumer<Identifier, AlcoholicDrinkData> provider, AlcoholicDrinkData data){
        provider.accept(data.getID(),data);
    }
}
