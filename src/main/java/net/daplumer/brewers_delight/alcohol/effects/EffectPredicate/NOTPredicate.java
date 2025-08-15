package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;

public record NOTPredicate(AlcoholEffectPredicate predicate) implements AlcoholEffectPredicate {
	public static final MapCodec<NOTPredicate> CODEC = AlcoholEffectPredicate.CODEC.xmap(NOTPredicate::new, NOTPredicate::predicate).fieldOf("not");
	public static final PacketCodec<RegistryByteBuf, NOTPredicate> PACKET_CODEC = AlcoholEffectPredicate.PACKET_CODEC.xmap(NOTPredicate::new, NOTPredicate::predicate);

	@Override
	public Serializer<?> getSerializer() {
		return NOT;
	}
	@Override
	public boolean test(AlcoholEffectContext context) {
		return !predicate.test(context);
	}
}
