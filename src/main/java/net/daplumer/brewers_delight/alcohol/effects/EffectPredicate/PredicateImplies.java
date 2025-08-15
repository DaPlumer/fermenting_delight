package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record PredicateImplies(AlcoholEffectPredicate given, AlcoholEffectPredicate implies) implements AlcoholEffectPredicate {
	public static final MapCodec<PredicateImplies> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			AlcoholEffectPredicate.CODEC.fieldOf("given").forGetter(PredicateImplies::given),
			AlcoholEffectPredicate.CODEC.fieldOf("implies").forGetter(PredicateImplies::implies)
			).apply(instance, PredicateImplies::new)
	);
	public static final PacketCodec<RegistryByteBuf, PredicateImplies> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, PredicateImplies::given,
			AlcoholEffectPredicate.PACKET_CODEC, PredicateImplies::implies,
			PredicateImplies::new
	);

	@Override
	public boolean test(AlcoholEffectContext context) {
		if(given.test(context)) return implies.test(context);
		return true;
	}

	@Override
	public Serializer<?> getSerializer() {
		return IMPLIES;
	}
}
