package net.daplumer.fermenters_delight.recipe.display;

import com.google.common.collect.Streams;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.resource.featuretoggle.FeatureSet;

import java.util.List;

public record CocktailRecipeDisplay(List<SlotDisplay> toppings, List<SlotDisplay> drinks, SlotDisplay result, SlotDisplay craftingStation) implements RecipeDisplay {
    public static final MapCodec<CocktailRecipeDisplay> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    SlotDisplay.CODEC.listOf(0,2).fieldOf("toppings").forGetter(CocktailRecipeDisplay::toppings),
                    SlotDisplay.CODEC.listOf(1,6).fieldOf("drinks").forGetter(CocktailRecipeDisplay::drinks),
                    SlotDisplay.CODEC.fieldOf("result").forGetter(CocktailRecipeDisplay::result),
                    SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(CocktailRecipeDisplay::craftingStation)
            ).apply(instance,CocktailRecipeDisplay::new)
    );
    public static final PacketCodec<RegistryByteBuf, CocktailRecipeDisplay> PACKET_CODEC = PacketCodec.tuple(
            SlotDisplay.PACKET_CODEC.collect(PacketCodecs.toList(2)),
            CocktailRecipeDisplay::toppings,
            SlotDisplay.PACKET_CODEC.collect(PacketCodecs.toList(6)),
            CocktailRecipeDisplay::drinks,
            SlotDisplay.PACKET_CODEC,
            CocktailRecipeDisplay::result,
            SlotDisplay.PACKET_CODEC,
            CocktailRecipeDisplay::craftingStation,
            CocktailRecipeDisplay::new
    );
    public static final RecipeDisplay.Serializer<CocktailRecipeDisplay> SERIALIZER = new Serializer<>(CODEC, PACKET_CODEC);

    @Override
    public SlotDisplay craftingStation() {
        return craftingStation;
    }

    @Override
    public Serializer<? extends RecipeDisplay> serializer() {
        return SERIALIZER;
    }

    @Override
    public boolean isEnabled(FeatureSet features) {
        return RecipeDisplay.super.isEnabled(features) && Streams.concat(toppings.stream(), drinks.stream()).allMatch(ingredient -> ingredient.isEnabled(features));
    }
}
