package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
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
    public boolean applyEffect(AlcoholEffectContext context) {
        AtomicBoolean bl = new AtomicBoolean(false);
        effects.forEach(effect -> bl.set(bl.get() || effect.applyEffect(context)));
        return bl.get();
    }

    @Override
    public List<Text> getTooltipText() {
        ArrayList<Text> texts = new ArrayList<>();
        for(AlcoholHalfEffect effect:effects){
            texts.addAll(effect.getTooltipText());
        }
        return texts;
    }

    public static void initialize(){}
    public static MultiEffect of(AlcoholHalfEffect... effects){
        return new MultiEffect(Arrays.stream(effects).toList());
    }
}
