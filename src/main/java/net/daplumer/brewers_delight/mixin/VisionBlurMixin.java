package net.daplumer.brewers_delight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Pool;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class VisionBlurMixin {
	@Shadow @Final
	private MinecraftClient client;
	@Shadow
	@Final private Pool pool;

	@Shadow @Final private BufferBuilderStorage buffers;

	@Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V"))
	void aVoid(RenderTickCounter renderTickCounter, CallbackInfo ci, @Local Profiler profiler){
		if (client.player == null) return;
		ClientPlayerEntity player = client.player;
		if(!player.hasStatusEffect(ModStatusEffects.VISION_BLUR) &! player.hasStatusEffect(ModStatusEffects.CREEPER_VISION)) return;
		RenderSystem.resetTextureMatrix();
		PostEffectProcessor postEffectProcessor = this.client.getShaderLoader().loadPostEffect(Identifier.ofVanilla(player.hasStatusEffect(ModStatusEffects.VISION_BLUR)?"blur":"creeper"), DefaultFramebufferSet.MAIN_ONLY);
		if (postEffectProcessor != null) {
			//noinspection deprecation
			postEffectProcessor.render(this.client.getFramebuffer(), pool);
		}

	}
}
