package io.macecrystal;

import io.macecrystal.config.OptimizerConfig;
import io.macecrystal.core.PredictionState;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MaceCrystalMod implements ClientModInitializer {
	public static final String MOD_ID = "macecrystal";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static OptimizerConfig config;
	private static final PredictionState STATE = new PredictionState();

	@Override
	public void onInitializeClient() {
		config = OptimizerConfig.load();
		LOGGER.info("MaceCrystal loaded (enabled={})", config.enabled);
	}

	public static OptimizerConfig config() {
		if (config == null) {
			config = OptimizerConfig.load();
		}
		return config;
	}

	public static PredictionState state() {
		return STATE;
	}
}
