package net.daplumer.brewing.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.Text;

public enum NullEffect implements AlcoholHalfEffect {
    INSTANCE;
    public static final MapCodec<NullEffect> CODEC = MapCodec.unit(INSTANCE);
    public static final PacketCodec<RegistryByteBuf, NullEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);
    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return NULL;
    }

    @Override
    public boolean applyEffect(Integer duration, LivingEntity user) {
        return true;
    }


    public static void initialize(){}
}
