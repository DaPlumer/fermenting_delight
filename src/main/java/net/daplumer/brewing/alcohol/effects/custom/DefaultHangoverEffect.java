package net.daplumer.brewing.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;

public record DefaultHangoverEffect(int level) implements AlcoholHalfEffect {
    public static DefaultHangoverEffect of(int level){
        return new DefaultHangoverEffect(level);
    }
    public static final MapCodec<DefaultHangoverEffect> CODEC = Codecs.NON_NEGATIVE_INT.xmap(DefaultHangoverEffect::new, DefaultHangoverEffect::level).fieldOf("level");
    public static final PacketCodec<RegistryByteBuf, DefaultHangoverEffect> PACKET_CODEC = PacketCodecs.INTEGER.xmap(DefaultHangoverEffect::new,DefaultHangoverEffect::level).cast();

    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return DEFAULT_HANGOVER;
    }

    @Override
    public boolean applyEffect(Integer duration, LivingEntity user) {
        return
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, level))||
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, duration, level))  ||
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, level));
    }


    public static void initialize(){}
}
