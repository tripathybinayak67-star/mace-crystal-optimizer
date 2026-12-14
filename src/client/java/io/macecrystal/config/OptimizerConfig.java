package io.macecrystal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import io.macecrystal.MaceCrystalMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class OptimizerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("macecrystal.json");

	public boolean enabled = true;
	public boolean crystalPrediction = true;
	public boolean windChargePrediction = true;
	public boolean spearCrystalPrediction = true;
	public boolean maceFallResetSync = true;
	public double maxWindBoostRange = 4.5;
	public long reconcileWindowMs = 350L;
	public double reconcileScale = 1.0;
	public int toggleKeyCode = InputConstants.KEY_F8;

	public static OptimizerConfig load() {
		if (!Files.exists(FILE)) {
			OptimizerConfig fresh = new OptimizerConfig();
			fresh.save();
			return fresh;
		}

		try (Reader reader = Files.newBufferedReader(FILE)) {
			OptimizerConfig parsed = GSON.fromJson(reader, OptimizerConfig.class);
			if (parsed == null) {
				parsed = new OptimizerConfig();
			}
			parsed.clamp();
			return parsed;
		} catch (Exception e) {
			MaceCrystalMod.LOGGER.warn("Failed reading config, falling back to defaults", e);
			OptimizerConfig fresh = new OptimizerConfig();
			fresh.save();
			return fresh;
		}
	}

	public void save() {
		clamp();
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			MaceCrystalMod.LOGGER.warn("Could not save config", e);
		}
	}

	private void clamp() {
		if (maxWindBoostRange < 1.5 || maxWindBoostRange > 6.0) {
			maxWindBoostRange = 4.5;
		}
		if (reconcileWindowMs < 100L || reconcileWindowMs > 1000L) {
			reconcileWindowMs = 350L;
		}
		if (reconcileScale < 0.0 || reconcileScale > 1.25) {
			reconcileScale = 1.0;
		}
	}
}
