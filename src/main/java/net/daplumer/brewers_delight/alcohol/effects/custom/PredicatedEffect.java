package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public record PredicatedEffect(AlcoholEffectPredicate predicate, AlcoholHalfEffect effect, Optional<AlcoholHalfEffect> failureEffect) implements AlcoholHalfEffect {
	public static final MapCodec<PredicatedEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			AlcoholEffectPredicate.CODEC.fieldOf("predicate").forGetter(PredicatedEffect::predicate),
			AlcoholHalfEffect.CODEC.fieldOf("effect").forGetter(PredicatedEffect::effect),
			AlcoholHalfEffect.CODEC.optionalFieldOf("failure_effect").forGetter(PredicatedEffect::failureEffect)
			).apply(instance, PredicatedEffect::new)
	);
	public static final PacketCodec<RegistryByteBuf, PredicatedEffect> PACKET_CODEC = PacketCodec.tuple(
			AlcoholEffectPredicate.PACKET_CODEC, PredicatedEffect::predicate,
			AlcoholHalfEffect.PACKET_CODEC, PredicatedEffect::effect,
			PacketCodecs.optional(AlcoholHalfEffect.PACKET_CODEC), PredicatedEffect::failureEffect,
			PredicatedEffect::new
	);
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return PREDICATED;
	}
	public PredicatedEffect(AlcoholEffectPredicate predicate, AlcoholHalfEffect effect){
		this(predicate, effect, Optional.empty());
	}
	public PredicatedEffect(AlcoholEffectPredicate predicate, AlcoholHalfEffect effect, AlcoholHalfEffect failureEffect){
		this(predicate, effect, Optional.of(failureEffect));
	}

	/**
	 * @param context data for applying the alcoholEffect
	 * @return if the effect was successfully applied
	 */
	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(!predicate.test(context)){
			failureEffect.ifPresent(value -> value.applyEffect(context));
			return false;
		}
		return effect.applyEffect(context);
	}

	@Override
	public List<MutableText> getTooltipText() {
		if(!(effect instanceof PredicatedEffect)){
			List<MutableText> texts = new ArrayList<>();
			texts.add(translatable("predicated_effect.if"));
			texts.addAll(predicate.getIndentedTooltip());
			texts.add(translatable("predicated_effect.apply"));
			texts.addAll(effect.getIndentedTexts());
			failureEffect.ifPresent(effect ->{
				texts.add(translatable("predicated_effect.otherwise"));
				texts.addAll(effect.getIndentedTexts());
			});
			return texts;
		}
		return effect.getTooltipText();
	}

}
