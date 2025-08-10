package net.daplumer.brewing.alcohol.effects.custom;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public record MultiEffect(List<AlcoholHalfEffect> effects) implements AlcoholHalfEffect {
    public static final MapCodec<MultiEffect> CODEC = Codec.list(AlcoholHalfEffect.CODEC).xmap(MultiEffect::new, MultiEffect::effects).fieldOf("effects");
    public static final PacketCodec<RegistryByteBuf, MultiEffect> PACKET_CODEC = PacketCodecs.<RegistryByteBuf, AlcoholHalfEffect>toList().apply(AlcoholHalfEffect.PACKET_CODEC).xmap(MultiEffect::new, MultiEffect::effects);
    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return MULTIPLE;
    }

    @Override
    public boolean applyEffect(Integer duration, LivingEntity user) {
        AtomicBoolean bl = new AtomicBoolean(false);
        effects.forEach(effect ->bl.set(bl.get() || effect.applyEffect(duration, user)));
        return bl.get();
    }

    public static void initialize(){}
    public static MultiEffect of(AlcoholHalfEffect... effects){
        return new MultiEffect(Arrays.stream(effects).toList());
    }
}
