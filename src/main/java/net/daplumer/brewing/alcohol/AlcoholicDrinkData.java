package net.daplumer.brewing.alcohol;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.custom.NullEffect;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.brewing.effects.Effects;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryOwner;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public record AlcoholicDrinkData(Identifier id, Identifier modelId, AlcoholConsumeData consumeEffect, int nutrition, float saturation , RegistryEntry<SoundEvent> drinkSound) {
    public AlcoholicDrinkData(Identifier id, AlcoholConsumeData consumeEffect, int nutrition, float saturation, RegistryEntry<SoundEvent> drinkSound){
        this(id,id,consumeEffect,nutrition,saturation,drinkSound);
    }
    public static final AlcoholicDrinkData DEFAULT = new AlcoholicDrinkData(Identifier.of(Brewing.MOD_ID,"default"),Identifier.of(Brewing.MOD_ID,"default"),
            new AlcoholConsumeData(0, NullEffect.INSTANCE,NullEffect.INSTANCE), 0, 0 , SoundEvents.ENTITY_GENERIC_DRINK);
    public static final MapCodec<AlcoholicDrinkData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(AlcoholicDrinkData::id),
            Identifier.CODEC.fieldOf("model_id").forGetter(AlcoholicDrinkData::modelId),
            AlcoholConsumeData.CODEC.codec().optionalFieldOf("consume_effect", AlcoholConsumeData.DEFAULT).forGetter(AlcoholicDrinkData::consumeEffect),
            Codecs.NON_NEGATIVE_INT.optionalFieldOf("nutrition", 0).forGetter(AlcoholicDrinkData::nutrition),
            Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("saturation", 0F).forGetter(AlcoholicDrinkData::saturation),
            SoundEvent.ENTRY_CODEC.optionalFieldOf("drink_sound", SoundEvents.ENTITY_GENERIC_DRINK).forGetter(AlcoholicDrinkData::drinkSound)
            ).apply(instance, AlcoholicDrinkData::new)
    );
    public static final PacketCodec<RegistryByteBuf, AlcoholicDrinkData> PACKET_CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, AlcoholicDrinkData::id,
            Identifier.PACKET_CODEC, AlcoholicDrinkData::modelId,
            AlcoholConsumeData.PACKET_CODEC, AlcoholicDrinkData::consumeEffect,
            PacketCodecs.VAR_INT, AlcoholicDrinkData::nutrition,
            PacketCodecs.FLOAT, AlcoholicDrinkData::saturation,
            SoundEvent.ENTRY_PACKET_CODEC, AlcoholicDrinkData::drinkSound,
            AlcoholicDrinkData::new
    );
    public RegistryEntry.Reference<AlcoholicDrinkData> toRegistryEntry(RegistryEntryOwner<AlcoholicDrinkData> owner){
        return new RegistryReference(owner);
    }
    private class RegistryReference extends RegistryEntry.Reference<AlcoholicDrinkData>{

        protected RegistryReference(RegistryEntryOwner<AlcoholicDrinkData> owner) {
            super(Type.STAND_ALONE, owner, RegistryKey.of(AlcoholDynamicRegistry.REGISTRY_KEY, id), AlcoholicDrinkData.this);
        }
    }
}
