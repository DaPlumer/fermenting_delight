package net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectPredicate;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;

import java.util.ArrayList;
import java.util.List;

public record NOTPredicate(AlcoholEffectPredicate predicate) implements AlcoholEffectPredicate {
	public static final MapCodec<NOTPredicate> CODEC = AlcoholEffectPredicate.CODEC.xmap(NOTPredicate::new, NOTPredicate::predicate).fieldOf("not");
	public static final PacketCodec<RegistryByteBuf, NOTPredicate> PACKET_CODEC = AlcoholEffectPredicate.PACKET_CODEC.xmap(NOTPredicate::new, NOTPredicate::predicate);

	@Override
	public Serializer<?> getSerializer() {
		return NOT;
	}

	@Override
	public List<MutableText> getTooltipText() {
		ArrayList<MutableText> texts = new ArrayList<>(predicate.getIndentedTooltip());
		texts.addFirst(AlcoholEffectPredicate.translatable("not"));
		return texts;
	}

	@Override
	public boolean test(AlcoholEffectContext context) {
		return !predicate.test(context);
	}
}
