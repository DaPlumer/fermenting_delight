package net.daplumer.fermenters_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.text.MutableText;

import java.util.List;

import static net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public class IgnitionEffect implements AlcoholHalfEffect {
	public static final IgnitionEffect INSTANCE = new IgnitionEffect();
	public static final MapCodec<IgnitionEffect> CODEC = MapCodec.unit(INSTANCE);
	public static final PacketCodec<RegistryByteBuf, IgnitionEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);
	public static IgnitionEffect create(){
		return new IgnitionEffect();
	}
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return IGNITION;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(!context.user().isTouchingWaterOrRain()){
			context.user().setOnFireForTicks(context.duration());
			return true;
		}
		return false;
	}

	@Override
	public List<MutableText> getTooltipText() {return List.of(translatable("ignition").withColor(0xeb3807));}
}
