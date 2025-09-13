package net.daplumer.brewers_delight.alcohol;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewers_delight.alcohol.effects.custom.GameCrashEffect;
import net.daplumer.brewers_delight.alcohol.effects.custom.NullEffect;
import net.daplumer.brewers_delight.alcohol.ordering.AlcoholicDataOrderInfo;
import net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.datagen.tools.Time;
import net.daplumer.brewers_delight.datagen.tools.json.AlcoholicDrinkBuilder;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

import static net.daplumer.brewers_delight.datagen.BrewingAlcoholicDrinkDataProvider.effect;

public record AlcoholicDrinkData(Identifier id, Identifier modelId, AlcoholConsumeData consumeEffect, int nutrition, float saturation , RegistryEntry<SoundEvent> drinkSound,
                                 AlcoholicDataOrderInfo order, AlcoholCup alcoholCup) implements Comparable<AlcoholicDrinkData> {
    public AlcoholicDrinkData(Identifier id, AlcoholConsumeData consumeEffect, int nutrition, float saturation, RegistryEntry<SoundEvent> drinkSound, AlcoholCup cup){
        this(id,id,consumeEffect,nutrition,saturation,drinkSound, AlcoholicDataOrderInfo.EMPTY, cup);
    }




    public static final AlcoholicDrinkData EMPTY = new AlcoholicDrinkData(BrewersDelight.id("default"),BrewersDelight.id("default"),
            new AlcoholConsumeData(
                Time.HOUR,
                GameCrashEffect.INSTANCE, //effect(ModStatusEffects.IMMORTAL),
                NullEffect.INSTANCE
            ), 99999, 999999 , SoundEvents.ENTITY_GENERIC_DRINK, AlcoholicDataOrderInfo.EMPTY, AlcoholCup.BAUBLE_BOTTLE);
    public static final MapCodec<AlcoholicDrinkData> CODEC = (RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(AlcoholicDrinkData::id),
            Identifier.CODEC.fieldOf("model_id").forGetter(AlcoholicDrinkData::modelId),
            AlcoholConsumeData.CODEC.codec().optionalFieldOf("consume_effect", AlcoholConsumeData.DEFAULT).forGetter(AlcoholicDrinkData::consumeEffect),
            Codecs.NON_NEGATIVE_INT.optionalFieldOf("nutrition", 0).forGetter(AlcoholicDrinkData::nutrition),
            Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("saturation", 0F).forGetter(AlcoholicDrinkData::saturation),
            SoundEvent.ENTRY_CODEC.optionalFieldOf("drink_sound", SoundEvents.ENTITY_GENERIC_DRINK).forGetter(AlcoholicDrinkData::drinkSound),
            AlcoholicDataOrderInfo.CODEC.forGetter(AlcoholicDrinkData::order),
            AlcoholCup.CODEC.fieldOf("cup").forGetter(AlcoholicDrinkData::alcoholCup)
            ).apply(instance, AlcoholicDrinkData::new)
    ));
    public static final PacketCodec<RegistryByteBuf, AlcoholicDrinkData> PACKET_CODEC = PacketCodecs.optional(PacketCodec.tuple(
            Identifier.PACKET_CODEC, AlcoholicDrinkData::id,
            Identifier.PACKET_CODEC, AlcoholicDrinkData::modelId,
            AlcoholConsumeData.PACKET_CODEC, AlcoholicDrinkData::consumeEffect,
            PacketCodecs.VAR_INT, AlcoholicDrinkData::nutrition,
            PacketCodecs.FLOAT, AlcoholicDrinkData::saturation,
            SoundEvent.ENTRY_PACKET_CODEC, AlcoholicDrinkData::drinkSound,
            AlcoholicDataOrderInfo.PACKET_CODEC, AlcoholicDrinkData::order,
            AlcoholCup.PACKET_CODEC, AlcoholicDrinkData::alcoholCup,
            AlcoholicDrinkData::new
    )).xmap(it -> it.orElse(AlcoholicDrinkData.EMPTY) , Optional::of);
    public ItemStack toItem(){
        return AlcoholicDrink.ofData(this);
    }

    @Override
    public int compareTo(@NotNull AlcoholicDrinkData o) {
        return id.compareTo(o.id);
    }
    public static void init(){

    }
}
