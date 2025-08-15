package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.predicate.entity.PlayerPredicate;

public record PlayerAlcoholEffectPredicate(PlayerPredicate predicate) implements AlcoholEffectPredicate {
	public static final MapCodec<PlayerAlcoholEffectPredicate> CODEC = PlayerPredicate.CODEC.xmap(PlayerAlcoholEffectPredicate::new,PlayerAlcoholEffectPredicate::predicate);
	public static final PacketCodec<RegistryByteBuf, PlayerAlcoholEffectPredicate> PACKET_CODEC = PacketCodecs.codec(CODEC.codec()).cast();
	@Override
	public Serializer<?> getSerializer() {
		return null;
	}

	/**
	 * Evaluates this predicate on the given argument.
	 *
	 * @param context the input argument
	 * @return {@code true} if the input argument matches the predicate,
	 * otherwise {@code false}
	 */
	@Override
	public boolean test(AlcoholEffectContext context) {
		return predicate.test(context.user(), null, null);
	}
}
