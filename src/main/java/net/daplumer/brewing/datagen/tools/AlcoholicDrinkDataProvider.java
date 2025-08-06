package net.daplumer.brewing.datagen.tools;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

abstract public class AlcoholicDrinkDataProvider extends FabricCodecDataProvider<AlcoholicDrinkData> {
    private final List<AlcoholicDrinkData> drinks = new ArrayList<>();
    private final AlcoholicDrinkCollection collection;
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
}
