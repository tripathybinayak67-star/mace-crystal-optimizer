package io.macecrystal.mixin;

import io.macecrystal.MaceCrystalMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class ClientTickMixin {
	@Shadow
	public ClientLevel level;

	@Unique
	private ClientLevel macecrystal$lastLevel;

	@Inject(method = "tick", at = @At("TAIL"))
	private void macecrystal$onClientTick(CallbackInfo ci) {
		if (level != macecrystal$lastLevel) {
			macecrystal$lastLevel = level;
			MaceCrystalMod.state().clear();
			return;
		}

		if (level != null) {
			long windowMs = MaceCrystalMod.config().reconcileWindowMs;
			MaceCrystalMod.state().prune(System.currentTimeMillis(), windowMs);
		}
	}
}
