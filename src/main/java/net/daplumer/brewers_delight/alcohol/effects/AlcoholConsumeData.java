package net.daplumer.brewers_delight.alcohol.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.effects.custom.NullEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.dynamic.Codecs;

public record AlcoholConsumeData(int duration, AlcoholHalfEffect instanceEffect, AlcoholHalfEffect hangoverEffect){
    public static AlcoholConsumeData of(int duration, AlcoholHalfEffect instanceEffect, AlcoholHalfEffect hangoverEffect){
        return new AlcoholConsumeData(duration, instanceEffect, hangoverEffect);
    }
    public static final AlcoholConsumeData DEFAULT = new AlcoholConsumeData(0, NullEffect.INSTANCE, NullEffect.INSTANCE);
    public static final MapCodec<AlcoholConsumeData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codecs.POSITIVE_INT.fieldOf("duration").forGetter(AlcoholConsumeData::duration),
            AlcoholHalfEffect.CODEC.fieldOf("instance_effect").forGetter(AlcoholConsumeData::instanceEffect),
            AlcoholHalfEffect.CODEC.fieldOf("hangover_effect").forGetter(AlcoholConsumeData::hangoverEffect)
    ).apply(instance, AlcoholConsumeData::new));
    public static final PacketCodec<RegistryByteBuf, AlcoholConsumeData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, AlcoholConsumeData::duration,
            AlcoholHalfEffect.PACKET_CODEC, AlcoholConsumeData::instanceEffect,
            AlcoholHalfEffect.PACKET_CODEC, AlcoholConsumeData::hangoverEffect,
            AlcoholConsumeData::new
    );
    public HangoverEffect createHangoverEffect(){
        return new HangoverEffect(duration, hangoverEffect);
    }
    public boolean hasHangover() {return !hangoverEffect.equals(NullEffect.INSTANCE);}
}
