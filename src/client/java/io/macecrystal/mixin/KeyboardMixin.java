package io.macecrystal.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import io.macecrystal.MaceCrystalMod;
import io.macecrystal.config.OptimizerConfig;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "keyPress", at = @At("TAIL"))
	private void macecrystal$onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
		if (action != InputConstants.PRESS || event.repeat() || !minecraft.mouseHandler.isMouseGrabbed()) {
			return;
		}

		OptimizerConfig cfg = MaceCrystalMod.config();
		if (event.key() != cfg.toggleKeyCode) {
			return;
		}

		cfg.enabled = !cfg.enabled;
		cfg.save();
		if (!cfg.enabled) {
			MaceCrystalMod.state().clear();
		}

		LocalPlayer player = minecraft.player;
		if (player != null) {
			String key = cfg.enabled ? "macecrystal.status.enabled" : "macecrystal.status.disabled";
			player.sendOverlayMessage(Component.translatable(key));
		}
	}
}
