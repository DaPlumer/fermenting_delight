package net.daplumer.brewing.alcohol.item_orginization;

import com.google.common.collect.Streams;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.entry.RegistryEntryListCodec;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public record CustomAlcoholIngredient(RegistryEntryList<Item> entries, Set<AlcoholSpecifier> availableDrinks) implements CustomIngredient {
    public static final Codec<CustomAlcoholIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryEntryListCodec.create(RegistryKeys.ITEM, Item.ENTRY_CODEC, false).fieldOf("other_items").forGetter(CustomAlcoholIngredient::entries),
            Codec.list(AlcoholSpecifier.CODEC).<Set<AlcoholSpecifier>>xmap(HashSet::new, ArrayList::new).fieldOf("allowed")
    ))

    @Override
    public boolean test(ItemStack stack) {
        if(stack.isOf(Brewing.ALCOHOLIC_DRINK)){
            Identifier id = stack.get(AlcoholicDrink.DRINK_DATA_COMPONENT_TYPE).getID();
            Boolean alcoholic = stack.contains(AlcoholicDrink.ALCOHOLIC);
            for(AlcoholSpecifier specifier : availableDrinks) if(specifier.matches(id,alcoholic)) return true;
            return false;
        }
        return entries.contains(stack.getRegistryEntry());
    }
    @Override
    public Stream<RegistryEntry<Item>> getMatchingItems() {
        return Streams.concat( entries.stream(),Stream.of(Registries.ITEM.getEntry(Brewing.ALCOHOLIC_DRINK)));
    }
    @Override
    public boolean requiresTesting() {
        return true;
    }
    public static final CustomIngredientSerializer<CustomAlcoholIngredient> SERIALIZER = CustomIngredientSerializer.register(new CustomIngredientSerializer<CustomIngredient>() {
        @Override
        public Identifier getIdentifier() {
            return Identifier.of(Brewing.MOD_ID, "alcohol_ingrediant");
        }

        @Override
        public MapCodec<CustomIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public PacketCodec<RegistryByteBuf, CustomIngredient> getPacketCodec() {
            return PACKET;
        }
    });

    /**
     * {@return the serializer for this ingredient}
     *
     * <p>The serializer must have been registered using {@link CustomIngredientSerializer#register}.
     */
    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return null;
    }
}
