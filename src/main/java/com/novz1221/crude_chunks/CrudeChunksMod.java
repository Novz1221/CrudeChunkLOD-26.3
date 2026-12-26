package com.novz1221.crude_chunks;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrudeChunksMod implements ClientModInitializer {
	public static final String MOD_ID = "crude_chunks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("CrudeChunkLOD initialized");
	}
}
