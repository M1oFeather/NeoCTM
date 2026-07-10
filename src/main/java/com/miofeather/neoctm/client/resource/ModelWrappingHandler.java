package com.miofeather.neoctm.client.resource;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import com.google.common.collect.ImmutableMap;

import com.miofeather.neoctm.client.config.NeoCtmConfig;
import com.miofeather.neoctm.client.model.CtmBakedModel;
import com.miofeather.neoctm.client.model.EmissiveBakedModel;
import com.miofeather.neoctm.client.model.QuadProcessors;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

public class ModelWrappingHandler {
	@Nullable
	private static volatile CtmPropertiesLoader.LoadingResult loadingResult;

	private final boolean wrapCtm;
	private final boolean wrapEmissive;
	private final ImmutableMap<ModelResourceLocation, BlockState> blockStateModelIds;

	private ModelWrappingHandler(boolean wrapCtm, boolean wrapEmissive) {
		this.wrapCtm = wrapCtm;
		this.wrapEmissive = wrapEmissive;
		blockStateModelIds = createBlockStateModelIdMap();
	}

	@Nullable
	public static ModelWrappingHandler create(boolean wrapCtm, boolean wrapEmissive) {
		if (!wrapCtm && !wrapEmissive) {
			return null;
		}
		return new ModelWrappingHandler(wrapCtm, wrapEmissive);
	}

	private static ImmutableMap<ModelResourceLocation, BlockState> createBlockStateModelIdMap() {
		ImmutableMap.Builder<ModelResourceLocation, BlockState> builder = ImmutableMap.builder();
		// Match code of ModelManager#bake
		for (Block block : BuiltInRegistries.BLOCK) {
			ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				ModelResourceLocation modelId = BlockModelShaper.stateToModelLocation(blockId, state);
				builder.put(modelId, state);
			}
		}
		return builder.build();
	}

	public BakedModel wrap(@Nullable BakedModel model, @UnknownNullability ResourceLocation resourceId, @UnknownNullability ModelResourceLocation topLevelId) {
		if (model != null && !model.isCustomRenderer() && (resourceId == null || !resourceId.equals(ModelBakery.MISSING_MODEL_LOCATION))) {
			if (wrapCtm) {
				if (topLevelId != null) {
					BlockState state = blockStateModelIds.get(topLevelId);
					if (state != null) {
						model = new CtmBakedModel(model, state);
					}
				}
			}
			if (wrapEmissive) {
				model = new EmissiveBakedModel(model);
			}
		}
		return model;
	}

	@ApiStatus.Internal
	public static void setLoadingResult(CtmPropertiesLoader.LoadingResult result) {
		loadingResult = result;
	}

	@ApiStatus.Internal
	public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
		CtmPropertiesLoader.LoadingResult result = loadingResult;
		boolean wrapCtm = false;
		if (result != null && NeoCtmConfig.INSTANCE.connectedTextures.get()) {
			var processorHolders = result.createProcessorHolders(event.getTextureGetter());
			QuadProcessors.reload(processorHolders);
			wrapCtm = !processorHolders.isEmpty();
			com.miofeather.neoctm.client.NeoCtmClient.LOGGER.info("Prepared {} CTM processors from {} property files", processorHolders.size(), result.getContainerCount());
		} else {
			QuadProcessors.reload(java.util.List.of());
			com.miofeather.neoctm.client.NeoCtmClient.LOGGER.warn("CTM model wrapping skipped because CTM properties were not ready");
		}

		boolean wrapEmissive = NeoCtmConfig.INSTANCE.emissiveTextures.get() && !EmissiveSpriteRegistry.isEmpty();
		if (wrapEmissive) {
			com.miofeather.neoctm.client.NeoCtmClient.LOGGER.info("Enabled emissive model wrapping");
		}

		ModelWrappingHandler wrappingHandler = create(wrapCtm, wrapEmissive);
		if (wrappingHandler != null) {
			event.getModels().replaceAll((modelId, model) -> wrappingHandler.wrap(model, modelId.id(), modelId));
		}
	}
}
