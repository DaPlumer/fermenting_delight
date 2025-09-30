package net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;

import java.util.ArrayList;
import java.util.List;

public record ANDPredicate(AlcoholEffectPredicate first, AlcoholEffectPredicate second) implements AlcoholEffectPredicate {
	public static final MapCodec<ANDPredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			AlcoholEffectPredicate.CODEC.fieldOf("first").forGetter(ANDPredicate::first),
			AlcoholEffectPredicate.CODEC.fieldOf("second").forGetter(ANDPredicate::second)
			).apply(instance, ANDPredicate::new)
	);
	public static final PacketCodec<RegistryByteBuf, ANDPredicate> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, ANDPredicate::first,
			AlcoholEffectPredicate.PACKET_CODEC, ANDPredicate::second,
			ANDPredicate::new
	);
	@Override
	public Serializer<?> getSerializer() {
		return AND;
	}

	@Override
	public List<MutableText> getTooltipText() {
		ArrayList<MutableText> texts = new ArrayList<>(first.getIndentedTooltip());
		texts.add(AlcoholEffectPredicate.translatable("and"));
		texts.addAll(second.getIndentedTooltip());
		return texts;
	}

	@Override
	public boolean test(AlcoholEffectContext context) {
		return first.test(context) && second.test(context);
	}
}
