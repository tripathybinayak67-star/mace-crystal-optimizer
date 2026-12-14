package io.macecrystal.core;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class CombatMath {
	private static final double WIND_KNOCKBACK_DIAMETER = 2.4;
	private static final double WIND_KNOCKBACK_SCALE = 1.22;
	private static final double SPEAR_CRYSTAL_REACH = 4.6;

	private CombatMath() {
	}

	public static boolean canBreakCrystal(LocalPlayer player, EndCrystal crystal) {
		if (crystal.isRemoved() || crystal.isInvulnerable()) {
			return false;
		}
		if (player.hasEffect(MobEffects.WEAKNESS)) {
			return player.getAttributeValue(Attributes.ATTACK_DAMAGE) > 0.0;
		}
		return true;
	}

	public static EndCrystal findSpearCrystalTarget(LocalPlayer player, ClientLevel level) {
		Vec3 start = player.getEyePosition();
		Vec3 end = start.add(player.getLookAngle().scale(SPEAR_CRYSTAL_REACH));
		AABB searchBox = player.getBoundingBox().expandTowards(player.getLookAngle().scale(SPEAR_CRYSTAL_REACH)).inflate(1.0);

		List<EndCrystal> candidates = level.getEntitiesOfClass(EndCrystal.class, searchBox, Entity::isAlive);
		EndCrystal best = null;
		double bestDistSqr = SPEAR_CRYSTAL_REACH * SPEAR_CRYSTAL_REACH;

		for (EndCrystal crystal : candidates) {
			AABB box = crystal.getBoundingBox().inflate(0.25);
			Optional<Vec3> hit = box.clip(start, end);
			if (hit.isPresent()) {
				double distSqr = start.distanceToSqr(hit.get());
				if (distSqr < bestDistSqr) {
					bestDistSqr = distSqr;
					best = crystal;
				}
			}
		}
		return best;
	}

	public static PredictedBurst estimateWindSelfBoost(LocalPlayer player, ClientLevel level, double maxRange) {
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		Vec3 end = eye.add(look.scale(maxRange));

		BlockHitResult hit = level.clip(new ClipContext(
				eye,
				end,
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				player
		));

		if (hit.getType() != HitResult.Type.BLOCK) {
			return null;
		}

		Vec3 impact = hit.getLocation();
		Vec3 targetCenter = player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
		double dist = impact.distanceTo(targetCenter);
		if (dist >= WIND_KNOCKBACK_DIAMETER) {
			return null;
		}

		double exposure = 1.0 - (dist / WIND_KNOCKBACK_DIAMETER);
		Vec3 dir = targetCenter.subtract(impact);
		double len = dir.length();
		if (len < 1.0E-4) {
			dir = new Vec3(0.0, 1.0, 0.0);
		} else {
			dir = dir.scale(1.0 / len);
		}

		// vanilla wind burst applies ~1.22 knockback scale with slight vertical lift
		double mag = exposure * WIND_KNOCKBACK_SCALE;
		double vx = clamp(dir.x * mag * 0.72, -1.15, 1.15);
		double vy = clamp(Math.max(dir.y * mag, exposure * 0.85), 0.12, 1.25);
		double vz = clamp(dir.z * mag * 0.72, -1.15, 1.15);

		return new PredictedBurst(new Vec3(vx, vy, vz), impact);
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

	public record PredictedBurst(Vec3 impulse, Vec3 impactPos) {}
}
