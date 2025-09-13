package net.daplumer.brewers_delight.mixin;

import net.daplumer.brewers_delight.alcohol.effects.custom.GameCrashEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Smoother;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mouse.class)
public abstract class MouseMixin implements GameCrashEffect.MouseAccessor {

	@Shadow private boolean leftButtonClicked;
	@Shadow private boolean middleButtonClicked;
	@Shadow private boolean rightButtonClicked;
	@Shadow private double x;
	@Shadow private double y;

	@Shadow private int activeButton;


	@Shadow private boolean cursorLocked;

	@Shadow @Final private MinecraftClient client;

	@Shadow @Final private Smoother cursorXSmoother;

	@Shadow @Final private Smoother cursorYSmoother;

	@Shadow protected abstract void onCursorPos(long window, double x, double y);

	@Shadow protected abstract void onMouseButton(long window, int button, int action, int mods);

	@Override
	public void setNotClicking() {
		leftButtonClicked = true;
		onMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_1, GLFW.GLFW_PRESS, 0);
		onMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_1, GLFW.GLFW_RELEASE, 0);
	}

	@Override
	public void setPos(double x, double y) {
		this.x = x;
		this.y = y;
		InputUtil.setCursorParameters(this.client.getWindow().getHandle(), InputUtil.GLFW_CURSOR_NORMAL, this.x, this.y);
	}

	@Override
	public void OnCursorPos(long window, double x, double y) {
		onCursorPos(window, x, y);
	}
}
