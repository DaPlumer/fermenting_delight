package net.daplumer.brewers_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectPredicate;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;

import java.util.ArrayList;
import java.util.List;

public record EffectReturnsPredicate(AlcoholHalfEffect effect) implements AlcoholEffectPredicate {
	public static final MapCodec<EffectReturnsPredicate> CODEC = AlcoholHalfEffect.CODEC.fieldOf("effect").xmap(EffectReturnsPredicate::new,EffectReturnsPredicate::effect);
	public static final PacketCodec<RegistryByteBuf, EffectReturnsPredicate> PACKET_CODEC = AlcoholHalfEffect.PACKET_CODEC.xmap(EffectReturnsPredicate::new, EffectReturnsPredicate::effect);
	@Override
	public Serializer<?> getSerializer() {
		return null;
	}

	@Override
	public List<MutableText> getTooltipText() {
		ArrayList<MutableText> texts = new ArrayList<>(effect.getIndentedTexts());
		if(texts.size() == 1) AlcoholEffectPredicate.translatable("effect").append(effect.getTooltipText().getFirst());
		else texts.addFirst(AlcoholEffectPredicate.translatable("effect"));
		return texts;
	}

	/**
	 * This will execute the effect
	 */
	@Override
	public boolean test(AlcoholEffectContext context) {
		return effect.applyEffect(context);
	}
}
