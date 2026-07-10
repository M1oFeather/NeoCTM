package com.miofeather.neoctm.client.resource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.miofeather.neoctm.client.NeoCtmClient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public class CtmPropertiesReloadListener implements PreparableReloadListener {
	public static final ResourceLocation ID = NeoCtmClient.asId("ctm_properties");
	public static final CtmPropertiesReloadListener INSTANCE = new CtmPropertiesReloadListener();

	@Override
	public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
		CompletableFuture<CtmPropertiesLoader.LoadingResult> loadingResult = CompletableFuture.supplyAsync(() -> {
			EmissiveSuffixLoader.load(manager);
			CtmPropertiesLoader.LoadingResult result = CtmPropertiesLoader.loadAllWithState(manager);
			ModelWrappingHandler.setLoadingResult(result);
			return result;
		}, backgroundExecutor);
		return loadingResult.thenCompose(barrier::wait).thenAcceptAsync(ModelWrappingHandler::setLoadingResult, gameExecutor);
	}
}
