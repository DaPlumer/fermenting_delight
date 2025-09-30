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

public record ORPredicate(AlcoholEffectPredicate first, AlcoholEffectPredicate second) implements AlcoholEffectPredicate {
	public static final MapCodec<ORPredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
					AlcoholEffectPredicate.CODEC.fieldOf("first").forGetter(ORPredicate::first),
					AlcoholEffectPredicate.CODEC.fieldOf("second").forGetter(ORPredicate::second)
			).apply(instance, ORPredicate::new)
	);
	public static final PacketCodec<RegistryByteBuf, ORPredicate> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, ORPredicate::first,
			AlcoholEffectPredicate.PACKET_CODEC, ORPredicate::second,
			ORPredicate::new
	);
	@Override
	public AlcoholEffectPredicate.Serializer<?> getSerializer() {
		return OR;
	}

	@Override
	public List<MutableText> getTooltipText() {
		ArrayList<MutableText> texts = new ArrayList<>(first.getIndentedTooltip());
		texts.add(AlcoholEffectPredicate.translatable("or"));
		texts.addAll(second.getIndentedTooltip());
		return texts;
	}

	@Override
	public boolean test(AlcoholEffectContext context) {
		return first.test(context) || second.test(context);
	}
}
