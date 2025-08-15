package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.Text;

import java.util.List;

public enum NullEffect implements AlcoholHalfEffect {
    INSTANCE;
    public static final MapCodec<NullEffect> CODEC = MapCodec.unit(INSTANCE);
    public static final PacketCodec<RegistryByteBuf, NullEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);
    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return NULL;
    }

    @Override
    public boolean applyEffect(AlcoholEffectContext context) {
        return true;
    }

    @Override
    public List<Text> getTooltipText() {
        return List.of();
    }

    public static void initialize(){}
}
