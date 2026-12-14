package io.macecrystal.mixin;

import io.macecrystal.MaceCrystalMod;
import io.macecrystal.config.OptimizerConfig;
import io.macecrystal.core.CombatMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class GameModeMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "attack", at = @At("TAIL"))
	private void macecrystal$afterAttack(Player player, Entity target, CallbackInfo ci) {
		OptimizerConfig cfg = MaceCrystalMod.config();
		if (!cfg.enabled || !(player instanceof LocalPlayer localPlayer)) {
			return;
		}
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}

		if (cfg.crystalPrediction && target instanceof EndCrystal crystal) {
			if (CombatMath.canBreakCrystal(localPlayer, crystal)) {
				int id = crystal.getId();
				level.removeEntity(id, Entity.RemovalReason.KILLED);
				MaceCrystalMod.state().markCrystalRemoved(id, System.currentTimeMillis());
			}
			return;
		}

		if (cfg.maceFallResetSync && target instanceof LivingEntity) {
			ItemStack held = localPlayer.getMainHandItem();
			if (held.is(Items.MACE) && MaceItem.canSmashAttack(localPlayer)) {
				localPlayer.resetFallDistance();
			}
		}
	}

	@Inject(method = "piercingAttack", at = @At("TAIL"))
	private void macecrystal$afterSpearJab(SwingAnimation swing, PiercingWeapon weapon, CallbackInfo ci) {
		OptimizerConfig cfg = MaceCrystalMod.config();
		if (!cfg.enabled || !cfg.spearCrystalPrediction) {
			return;
		}
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null) {
			return;
		}
		if (!player.getMainHandItem().is(ItemTags.SPEARS)) {
			return;
		}

		EndCrystal crystal = CombatMath.findSpearCrystalTarget(player, level);
		if (crystal != null && CombatMath.canBreakCrystal(player, crystal)) {
			int id = crystal.getId();
			level.removeEntity(id, Entity.RemovalReason.KILLED);
			MaceCrystalMod.state().markCrystalRemoved(id, System.currentTimeMillis());
		}
	}

	@Inject(method = "useItem", at = @At("HEAD"))
	private void macecrystal$beforeUseItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		OptimizerConfig cfg = MaceCrystalMod.config();
		if (!cfg.enabled || !cfg.windChargePrediction || !(player instanceof LocalPlayer localPlayer)) {
			return;
		}
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}

		ItemStack stack = localPlayer.getItemInHand(hand);
		if (!stack.is(Items.WIND_CHARGE) || localPlayer.getCooldowns().isOnCooldown(stack)) {
			return;
		}

		CombatMath.PredictedBurst burst = CombatMath.estimateWindSelfBoost(localPlayer, level, cfg.maxWindBoostRange);
		if (burst == null) {
			return;
		}

		localPlayer.addDeltaMovement(burst.impulse());
		localPlayer.resetFallDistance();
		MaceCrystalMod.state().recordBoost(burst.impulse(), burst.impactPos(), System.currentTimeMillis());
	}
}
