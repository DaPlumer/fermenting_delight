package net.daplumer.brewing.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;

public record StatusEffectEffect(RegistryEntry<StatusEffect> effect, int amplifier) implements AlcoholHalfEffect {
    public static StatusEffectEffect of(RegistryEntry<StatusEffect> effect){
        return new StatusEffectEffect(effect, 0);
    }
    public static StatusEffectEffect of(RegistryEntry<StatusEffect> effect, int amplifier){
        return new StatusEffectEffect(effect, amplifier);
    }
    public static final MapCodec<StatusEffectEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StatusEffect.ENTRY_CODEC.fieldOf("effect").forGetter(StatusEffectEffect::effect),
            Codecs.rangedInt(0,255).optionalFieldOf("amplifier", 0).forGetter(StatusEffectEffect::amplifier)
    ).apply(instance, StatusEffectEffect::new));
    public static final PacketCodec<RegistryByteBuf, StatusEffectEffect> PACKET_CODEC = PacketCodec.tuple(
            StatusEffect.ENTRY_PACKET_CODEC, StatusEffectEffect::effect,
            PacketCodecs.VAR_INT, StatusEffectEffect::amplifier,
            StatusEffectEffect::new
    );

    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return STATUS_EFFECT;
    }

    @Override
    public boolean applyEffect(Integer duration, LivingEntity user) {
        return user.addStatusEffect(new StatusEffectInstance(effect,duration,amplifier));
    }

    public static void initialize(){}
}
