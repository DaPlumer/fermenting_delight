package net.daplumer.fermenters_delight.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Screen.class)
public class ScreenMixin {
	@ModifyReturnValue(method = "shouldCloseOnEsc", at = @At("RETURN"))
	boolean aBoolean(boolean original){return original &! FermentersDelight.trolled;}
}
