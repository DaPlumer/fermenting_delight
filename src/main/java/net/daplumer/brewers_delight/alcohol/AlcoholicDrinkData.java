package net.daplumer.brewers_delight.alcohol;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewers_delight.alcohol.effects.custom.NullEffect;
import net.daplumer.brewers_delight.alcohol.ordering.AlcoholicDataOrderInfo;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryCodecs;
import net.minecraft.registry.entry.RegistryElementCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import org.jetbrains.annotations.NotNull;

public record AlcoholicDrinkData(Identifier id, Identifier modelId, AlcoholConsumeData consumeEffect, int nutrition, float saturation , RegistryEntry<SoundEvent> drinkSound,
                                 AlcoholicDataOrderInfo order) implements Comparable<AlcoholicDrinkData> {
    public AlcoholicDrinkData(Identifier id, AlcoholConsumeData consumeEffect, int nutrition, float saturation, RegistryEntry<SoundEvent> drinkSound, Either<Identifier, Identifier> order){
        this(id,id,consumeEffect,nutrition,saturation,drinkSound, AlcoholicDataOrderInfo.EMPTY);
    }




    public static final AlcoholicDrinkData EMPTY = new AlcoholicDrinkData(Identifier.of(BrewersDelight.MOD_ID,"default"),Identifier.of(BrewersDelight.MOD_ID,"default"),
            new AlcoholConsumeData(0, NullEffect.INSTANCE,NullEffect.INSTANCE), 0, 0 , SoundEvents.ENTITY_GENERIC_DRINK, AlcoholicDataOrderInfo.EMPTY);
    public static final MapCodec<AlcoholicDrinkData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(AlcoholicDrinkData::id),
            Identifier.CODEC.fieldOf("model_id").forGetter(AlcoholicDrinkData::modelId),
            AlcoholConsumeData.CODEC.codec().optionalFieldOf("consume_effect", AlcoholConsumeData.DEFAULT).forGetter(AlcoholicDrinkData::consumeEffect),
            Codecs.NON_NEGATIVE_INT.optionalFieldOf("nutrition", 0).forGetter(AlcoholicDrinkData::nutrition),
            Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("saturation", 0F).forGetter(AlcoholicDrinkData::saturation),
            SoundEvent.ENTRY_CODEC.optionalFieldOf("drink_sound", SoundEvents.ENTITY_GENERIC_DRINK).forGetter(AlcoholicDrinkData::drinkSound),
            AlcoholicDataOrderInfo.CODEC.forGetter(AlcoholicDrinkData::order)
            ).apply(instance, AlcoholicDrinkData::new)
    );
    public static final PacketCodec<RegistryByteBuf, AlcoholicDrinkData> PACKET_CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, AlcoholicDrinkData::id,
            Identifier.PACKET_CODEC, AlcoholicDrinkData::modelId,
            AlcoholConsumeData.PACKET_CODEC, AlcoholicDrinkData::consumeEffect,
            PacketCodecs.VAR_INT, AlcoholicDrinkData::nutrition,
            PacketCodecs.FLOAT, AlcoholicDrinkData::saturation,
            SoundEvent.ENTRY_PACKET_CODEC, AlcoholicDrinkData::drinkSound,
            AlcoholicDataOrderInfo.PACKET_CODEC, AlcoholicDrinkData::order,
            AlcoholicDrinkData::new
    );
    public ItemStack toItem(){
        return AlcoholicDrink.ofData(this);
    }
    public RegistryEntry<AlcoholicDrinkData> toRegistryEntry(){
        return RegistryEntry.of(this);
    }
    @Override
    public int compareTo(@NotNull AlcoholicDrinkData o) {
        return id.compareTo(o.id);
    }
    public static void init(){

    }
}
