package net.daplumer.brewing.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrink;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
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

    public AlcoholicDrinkIngredient(RegistryEntryList<AlcoholicDrinkData> data) {
        this.data = data;
    }
    public static AlcoholicDrinkIngredient ofTag(RegistryEntryList<AlcoholicDrinkData> data){
        return new AlcoholicDrinkIngredient(data);
    }
    @Override
    public boolean test(ItemStack stack) {
        if (stack.contains(AlcoholicDrink.CONSUME_DATA)){
            AlcoholicDrinkData data1 = stack.get(AlcoholicDrink.CONSUME_DATA);
            return data.stream().map(RegistryEntry::value).map(AlcoholicDrinkData::id).anyMatch(Predicate.isEqual(data1.id()));
        }
        return false;
    }

    /**
     * {@return the list of stacks that match this ingredient.}
     *
     * <p>The following guidelines should be followed for good compatibility:
     * <ul>
     *     <li>These stacks are generally used for display purposes, and need not be exhaustive or perfectly accurate.</li>
     *     <li>An exception is ingredients that {@linkplain #requiresTesting() don't require testing},
     *     for which it is important that the returned stacks correspond exactly to all the accepted {@link Item}s.</li>
     *     <li>The ingredient should try to return at least one stack with each accepted {@link Item}.
     *     This allows mods that inspect the ingredient to figure out which stacks it might accept.</li>
     * </ul>
     *
     * <p>Note: no caching needs to be done by the implementation, this is already handled by the ingredient itself.
     */
    @Override
    public Stream<RegistryEntry<Item>> getMatchingItems() {
        return Stream.of(Registries.ITEM.getEntry(Brewing.ALCOHOLIC_DRINK));
    }

    /**
     * Returns whether this ingredient always requires {@linkplain #test direct stack testing}.
     *
     * @return {@code false} if this ingredient ignores NBT data when matching stacks, {@code true} otherwise
     * @see FabricIngredient#requiresTesting()
     */
    @Override
    public boolean requiresTesting() {
        return true;
    }

    /**
     * {@return the serializer for this ingredient}
     *
     * <p>The serializer must have been registered using {@link CustomIngredientSerializer#register}.
     */
    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }
    public static final CustomIngredientSerializer<AlcoholicDrinkIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
        @Override
        public Identifier getIdentifier() {
            return Identifier.of(Brewing.MOD_ID, "alcoholic_drink_ingredient_serializer");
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
