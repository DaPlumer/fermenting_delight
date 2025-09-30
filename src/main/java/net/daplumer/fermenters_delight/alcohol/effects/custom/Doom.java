package net.daplumer.fermenters_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;

import java.util.List;

public enum Doom implements AlcoholHalfEffect {
	INSTANCE;
	public static final MapCodec<Doom> CODEC = MapCodec.unit(INSTANCE);
	public static final PacketCodec<RegistryByteBuf, Doom> PACKET_CODEC = PacketCodec.unit(INSTANCE);
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return null;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		try{
			Runtime.getRuntime().exec(System.getProperty("user.dir").replaceFirst("\\\\[^\\\\]*$", "") + "\\doom-win64\\run.exe");
			return true;
		} catch (Exception e){
			return false;
		}
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of();
	}
}
