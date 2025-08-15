package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record XORPredicate(AlcoholEffectPredicate first, AlcoholEffectPredicate second) implements AlcoholEffectPredicate {
	public static final MapCodec<XORPredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
					AlcoholEffectPredicate.CODEC.fieldOf("first").forGetter(XORPredicate::first),
					AlcoholEffectPredicate.CODEC.fieldOf("second").forGetter(XORPredicate::second)
			).apply(instance, XORPredicate::new)
	);
	public static final PacketCodec<RegistryByteBuf, XORPredicate> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, XORPredicate::first,
			AlcoholEffectPredicate.PACKET_CODEC, XORPredicate::second,
			XORPredicate::new
	);
	@Override
	public Serializer<?> getSerializer() {
		return XOR;
	}
	@Override
	public boolean test(AlcoholEffectContext context) {
		return first.test(context) != second.test(context);
	}
}
