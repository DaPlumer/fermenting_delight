package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.awt.Toolkit;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.mixin.client.gametest.input.MouseAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.navigation.GuiNavigationType;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.awt.event.InputEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

public enum GameCrashEffect implements AlcoholHalfEffect {
	INSTANCE;
	public static final Identifier TROLL_CRASH_PACKET = BrewersDelight.id("crash_game_intentionally");
	public static final MapCodec<GameCrashEffect> CODEC = MapCodec.unit(INSTANCE);
	public static final PacketCodec<RegistryByteBuf, GameCrashEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return CRASH;
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		if(context.user() instanceof ServerPlayerEntity serverPlayer) ServerPlayNetworking.send(serverPlayer, TrollPayload.INSTANCE);
		BrewersDelight.trolled = true;
		MinecraftClient client = MinecraftClient.getInstance();
		Window window = client.getWindow();
		Mouse mouse = client.mouse;
		//client.openGameMenu(true);
		GameCrashEffect.MouseAccessor accessor = (GameCrashEffect.MouseAccessor) mouse;
		if(window.isFullscreen()) window.toggleFullscreen();
		mouse.unlockCursor();
		accessor.setPos((window.getWidth() + BrewersDelight.Offset) * .1 + .9 * mouse.getX(), (BrewersDelight.Offset) * .1 + .9 * mouse.getY());
		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {
		return List.of(Text.literal("**********").fillStyle(Style.EMPTY.withObfuscated(true)));
	}
	public interface MouseAccessor{
		void setNotClicking();
		void setPos(double x, double y);
		void OnCursorPos(long window, double x, double y);
	}
	public enum TrollPayload implements CustomPayload {
		INSTANCE;
		public static final PacketCodec<PacketByteBuf, TrollPayload> CODEC = PacketCodec.unit(INSTANCE);
		public static final Id<TrollPayload> ID = new Id<>(TROLL_CRASH_PACKET);
		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}
}
