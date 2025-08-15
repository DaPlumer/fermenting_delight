package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.List;

public record AllTruePredicate(List<AlcoholEffectPredicate> predicates) implements AlcoholEffectPredicate {
	public static final MapCodec<AllTruePredicate> CODEC = Codec.list(AlcoholEffectPredicate.CODEC, 3, Integer.MAX_VALUE).fieldOf("predicates").xmap(AllTruePredicate::new, AllTruePredicate::predicates);
	public static final PacketCodec<RegistryByteBuf, AllTruePredicate> PACKET_CODEC = PacketCodecs.<RegistryByteBuf, AlcoholEffectPredicate>toList().apply(AlcoholEffectPredicate.PACKET_CODEC).xmap(AllTruePredicate::new, AllTruePredicate::predicates);
	@Override
	public Serializer<?> getSerializer() {
		return ALL;
	}
	@Override
	public boolean test(AlcoholEffectContext context) {
		return predicates.stream().allMatch(predicate -> predicate.test(context));
	}
}
