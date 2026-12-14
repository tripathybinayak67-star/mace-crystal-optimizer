package io.macecrystal.core;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class PredictionState {
	public record PendingBoost(Vec3 impulse, Vec3 origin, long timestampMs) {}

	private final Map<Integer, Long> removedCrystals = new HashMap<>();
	private final Deque<PendingBoost> pendingBoosts = new ArrayDeque<>();

	public void markCrystalRemoved(int entityId, long nowMs) {
		removedCrystals.put(entityId, nowMs);
	}

	public boolean consumeRemovedCrystal(int entityId) {
		return removedCrystals.remove(entityId) != null;
	}

	public void recordBoost(Vec3 impulse, Vec3 origin, long nowMs) {
		if (pendingBoosts.size() >= 6) {
			pendingBoosts.pollFirst();
		}
		pendingBoosts.addLast(new PendingBoost(impulse, origin, nowMs));
	}

	public PendingBoost consumeMatchingBoost(Vec3 serverImpulse, long nowMs, long windowMs) {
		prune(nowMs, windowMs);
		if (pendingBoosts.isEmpty()) {
			return null;
		}

		// match oldest unconsumed boost that points roughly along the server impulse
		Iterator<PendingBoost> it = pendingBoosts.iterator();
		while (it.hasNext()) {
			PendingBoost boost = it.next();
			if (serverImpulse.dot(boost.impulse()) > 0.0 || serverImpulse.y > 0.15) {
				it.remove();
				return boost;
			}
		}
		return null;
	}

	public boolean hasRecentBoostNear(Vec3 center, long nowMs, long windowMs) {
		prune(nowMs, windowMs);
		for (PendingBoost boost : pendingBoosts) {
			if (boost.origin().distanceToSqr(center) <= 9.0) {
				return true;
			}
		}
		return false;
	}

	public void prune(long nowMs, long windowMs) {
		long crystalCutoff = nowMs - Math.max(windowMs, 450L);
		removedCrystals.entrySet().removeIf(entry -> entry.getValue() < crystalCutoff);

		long boostCutoff = nowMs - windowMs;
		while (!pendingBoosts.isEmpty() && pendingBoosts.peekFirst().timestampMs() < boostCutoff) {
			pendingBoosts.pollFirst();
		}
	}

	public void clear() {
		removedCrystals.clear();
		pendingBoosts.clear();
	}
}
