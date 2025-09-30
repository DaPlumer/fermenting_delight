package net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;

import java.util.ArrayList;
import java.util.List;

public record AnyTruePredicate(List<AlcoholEffectPredicate> predicates) implements AlcoholEffectPredicate {
	public static final MapCodec<AnyTruePredicate> CODEC = Codec.list(AlcoholEffectPredicate.CODEC, 3, Integer.MAX_VALUE).fieldOf("predicates").xmap(AnyTruePredicate::new, AnyTruePredicate::predicates);
	public static final PacketCodec<RegistryByteBuf, AnyTruePredicate> PACKET_CODEC = PacketCodecs.<RegistryByteBuf, AlcoholEffectPredicate>toList().apply(AlcoholEffectPredicate.PACKET_CODEC).xmap(AnyTruePredicate::new, AnyTruePredicate::predicates);
	@Override
	public Serializer<?> getSerializer() {
		return ANY;
	}

	@Override
	public List<MutableText> getTooltipText() {
		ArrayList<MutableText> texts = new ArrayList<>();
		MutableText and = AlcoholEffectPredicate.translatable("or");
		for(int i = 0; i < predicates.size() - 1; i++ ){
			texts.addAll(predicates.get(i).getTooltipText());
			texts.add(and);
		}
		texts.addAll(predicates.getLast().getTooltipText());
		return texts;
	}

	@Override
	public boolean test(AlcoholEffectContext context) {
		return predicates.stream().anyMatch(predicate -> predicate.test(context));
	}
}
