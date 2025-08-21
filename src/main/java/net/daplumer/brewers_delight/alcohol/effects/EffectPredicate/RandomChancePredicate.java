package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.dynamic.Codecs;

import java.util.Map;

public record RandomChancePredicate(float probability) implements AlcoholEffectPredicate {
	public static final MapCodec<RandomChancePredicate> CODEC = Codecs.rangedInclusiveFloat(0, 1).fieldOf("probability").xmap(RandomChancePredicate::new,RandomChancePredicate::probability);
	public static final PacketCodec<RegistryByteBuf, RandomChancePredicate> PACKET_CODEC = PacketCodecs.FLOAT.xmap(RandomChancePredicate::new,RandomChancePredicate::probability).cast();

	@Override
	public Serializer<?> getSerializer() {
		return RANDOM;
	}
	@Override
	public boolean test(AlcoholEffectContext context) {
		return context.random().nextFloat() < probability;
	}
}
