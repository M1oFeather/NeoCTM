package com.miofeather.neoctm.client;

import com.miofeather.neoctm.client.config.NeoCtmConfig;
import com.miofeather.neoctm.client.config.NeoCtmConfigScreen;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class NeoCtmClientUi {
	private NeoCtmClientUi() {
	}

	public static void registerConfigScreen() {
		ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
				() -> (container, parent) -> new NeoCtmConfigScreen(parent, NeoCtmConfig.INSTANCE));
	}
}
