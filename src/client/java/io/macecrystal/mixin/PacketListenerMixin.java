package io.macecrystal.mixin;

import io.macecrystal.MaceCrystalMod;
import io.macecrystal.config.OptimizerConfig;
import io.macecrystal.core.PredictionState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class PacketListenerMixin {
	@Inject(method = "handleAddEntityMotion", at = @At("HEAD"), cancellable = true)
	private void macecrystal$reconcileImpulse(ClientboundAddEntityMotionPacket packet, CallbackInfo ci) {
		OptimizerConfig cfg = MaceCrystalMod.config();
		if (!cfg.enabled || !cfg.windChargePrediction) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || packet.id() != player.getId()) {
			return;
		}

		long now = System.currentTimeMillis();
		Vec3 serverImpulse = packet.impulse();
		PredictionState.PendingBoost pending = MaceCrystalMod.state().consumeMatchingBoost(
				serverImpulse,
				now,
				cfg.reconcileWindowMs
		);
		if (pending == null) {
			return;
		}

		// apply only the residual delta so the player is not double-boosted
		Vec3 residual = serverImpulse.subtract(pending.impulse().scale(cfg.reconcileScale));
		if (residual.lengthSqr() > 1.0E-4) {
			player.addDeltaMovement(residual);
		}
		ci.cancel();
	}

	@Inject(method = "handleRemoveEntities", at = @At("HEAD"))
	private void macecrystal$onRemoveEntities(ClientboundRemoveEntitiesPacket packet, CallbackInfo ci) {
		PredictionState state = MaceCrystalMod.state();
		packet.entityIds().forEach(state::consumeRemovedCrystal);
	}
}
