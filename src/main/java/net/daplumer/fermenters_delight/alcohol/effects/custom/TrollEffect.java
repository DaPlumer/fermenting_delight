package net.daplumer.fermenters_delight.alcohol.effects.custom;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholHalfEffect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.net.URI;
import java.util.List;

public enum TrollEffect implements AlcoholHalfEffect {
	INSTANCE;

	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return TROLL;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(context.user() instanceof ServerPlayerEntity serverPlayer) ServerPlayNetworking.send(serverPlayer, TrollEffect.TrollPayload.INSTANCE);
		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of();
	}
	public static final Identifier TROLL_PACKET = FermentersDelight.id("troll");
	public enum TrollPayload implements CustomPayload {
		INSTANCE;
		public static final PacketCodec<PacketByteBuf, TrollEffect.TrollPayload> CODEC = PacketCodec.unit(INSTANCE);
		public static final Id<TrollEffect.TrollPayload> ID = new Id<>(TROLL_PACKET);
		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}
}
