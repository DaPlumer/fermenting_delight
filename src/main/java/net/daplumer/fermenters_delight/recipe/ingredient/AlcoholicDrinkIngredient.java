package net.daplumer.fermenters_delight.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.fermenters_delight.alcohol.ordering.AlcoholicDataOrderInfo;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public record AlcoholicDrinkIngredient(Identifier id, Optional<Identifier> modelId) implements CustomIngredient {
    public static final PacketCodec<RegistryByteBuf, AlcoholicDrinkIngredient> PACKET_CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, AlcoholicDrinkIngredient::id,
            PacketCodecs.optional(Identifier.PACKET_CODEC), AlcoholicDrinkIngredient::modelId,
            AlcoholicDrinkIngredient::new
    );
    public static final MapCodec<AlcoholicDrinkIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(AlcoholicDrinkIngredient::id),
            Identifier.CODEC.optionalFieldOf("model_id").forGetter(AlcoholicDrinkIngredient::modelId)
            ).apply(instance, AlcoholicDrinkIngredient::new)
    );
    @Override
    public boolean test(ItemStack stack) {
        if (stack.contains(FermentersDelightComponentTypes.CONSUME_DATA)){
            return Objects.equals(stack.get(FermentersDelightComponentTypes.CONSUME_DATA).id(),id);
        }
        return false;
    }
    @Override
    public Stream<RegistryEntry<Item>> getMatchingItems() {
        return Stream.of(Registries.ITEM.getEntry(FermentersDelight.ALCOHOL_DRINK));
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
            return Identifier.of(FermentersDelight.MOD_ID, "alcoholic_drink_ingredient_serializer");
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

    @Override
    public SlotDisplay toDisplay() {
        return new SlotDisplay.StackSlotDisplay(AlcoholicDrink.ofData(new AlcoholicDrinkData(id,modelId.orElse(id), AlcoholConsumeData.DEFAULT, 0, 0, SoundEvents.ENTITY_GENERIC_DRINK, AlcoholicDataOrderInfo.EMPTY, AlcoholCup.CUP)));
    }
}
