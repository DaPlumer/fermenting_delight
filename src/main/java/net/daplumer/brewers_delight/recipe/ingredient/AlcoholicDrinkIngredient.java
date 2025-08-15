package net.daplumer.brewers_delight.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryElementCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.entry.RegistryEntryListCodec;
import net.minecraft.util.Identifier;

import java.util.function.Predicate;
import java.util.stream.Stream;

public record AlcoholicDrinkIngredient(RegistryEntryList<AlcoholicDrinkData> data) implements CustomIngredient {
    public static final PacketCodec<RegistryByteBuf, AlcoholicDrinkIngredient> PACKET_CODEC = PacketCodecs.registryEntryList(AlcoholDynamicRegistry.REGISTRY_KEY).xmap(AlcoholicDrinkIngredient::new, AlcoholicDrinkIngredient::data);
    public static final MapCodec<AlcoholicDrinkIngredient> CODEC = RegistryEntryListCodec.create(AlcoholDynamicRegistry.REGISTRY_KEY, RegistryElementCodec.of(AlcoholDynamicRegistry.REGISTRY_KEY, AlcoholicDrinkData.CODEC.codec()), false).xmap(
            AlcoholicDrinkIngredient::new,AlcoholicDrinkIngredient::data
    ).fieldOf("entries");

    @Override
    public boolean test(ItemStack stack) {
        if (stack.contains(AlcoholicDrink.CONSUME_DATA)){
            AlcoholicDrinkData data1 = stack.get(AlcoholicDrink.CONSUME_DATA);
            return data.stream().map(RegistryEntry::value).map(AlcoholicDrinkData::id).anyMatch(Predicate.isEqual(data1.id()));
        }
        return false;
    }
    @Override
    public Stream<RegistryEntry<Item>> getMatchingItems() {
        return Stream.of(Registries.ITEM.getEntry(BrewersDelight.ALCOHOLIC_DRINK));
    }
    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }
    public static final CustomIngredientSerializer<AlcoholicDrinkIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
        @Override
        public Identifier getIdentifier() {
            return Identifier.of(BrewersDelight.MOD_ID, "alcoholic_drink_ingredient_serializer");
        }

        @Override
        public MapCodec<AlcoholicDrinkIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public PacketCodec<RegistryByteBuf, AlcoholicDrinkIngredient> getPacketCodec() {
            return PACKET_CODEC;
        }
    };
    public static void initialize(){
        CustomIngredientSerializer.register(SERIALIZER);
    }
}
