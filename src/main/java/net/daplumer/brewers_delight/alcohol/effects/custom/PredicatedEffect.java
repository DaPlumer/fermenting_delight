package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public record PredicatedEffect(AlcoholEffectPredicate predicate, AlcoholHalfEffect effect) implements AlcoholHalfEffect {
	public static final MapCodec<PredicatedEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			AlcoholEffectPredicate.CODEC.fieldOf("predicate").forGetter(PredicatedEffect::predicate),
			AlcoholHalfEffect.CODEC.fieldOf("effect").forGetter(PredicatedEffect::effect)
			).apply(instance, PredicatedEffect::new)
	);
	public static final PacketCodec<RegistryByteBuf, PredicatedEffect> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, PredicatedEffect::predicate,
			AlcoholHalfEffect.PACKET_CODEC, PredicatedEffect::effect,
			PredicatedEffect::new
	);
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return PREDICATED;
	}

	/**
	 * @param context data for applying the alcoholEffect
	 * @return if the effect was successfully applied
	 */
	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(!predicate.test(context)) return false;
		return effect.applyEffect(context);
	}

	@Override
	public List<Text> getTooltipText() {
		if(!(effect instanceof PredicatedEffect)){
			List<Text> texts = new ArrayList<>();
			texts.add(Text.translatable("tooltip.alcohol_effect.predicated"));
			texts.addAll(effect.getTooltipText().stream().map(text -> Text.literal("    ").append(text)).toList());
			return texts;
		}
		return effect.getTooltipText();
	}

}
