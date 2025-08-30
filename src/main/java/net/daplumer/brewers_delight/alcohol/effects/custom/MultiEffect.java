package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect.indented;
import static net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public record MultiEffect(List<AlcoholHalfEffect> effects) implements AlcoholHalfEffect {
    public static final MapCodec<MultiEffect> CODEC = Codec.list(AlcoholHalfEffect.CODEC).xmap(MultiEffect::new, MultiEffect::effects).fieldOf("effects");
    public static final PacketCodec<RegistryByteBuf, MultiEffect> PACKET_CODEC = PacketCodecs.<RegistryByteBuf, AlcoholHalfEffect>toList().apply(AlcoholHalfEffect.PACKET_CODEC).xmap(MultiEffect::new, MultiEffect::effects);
    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return MULTIPLE;
    }

    @Override
    public boolean applyEffect(AlcoholEffectContext context) {
        effects.forEach(effect -> effect.applyEffect(context));
        return true;
    }

    @Override
    public List<MutableText> getTooltipText() {
        return effects.stream().flatMap(effect -> effect.getTooltipText().stream()).toList();
    }
    public static MultiEffect of(AlcoholHalfEffect... effects){
        return new MultiEffect(Arrays.stream(effects).toList());
    }
}
