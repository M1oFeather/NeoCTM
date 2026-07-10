package com.miofeather.neoctm.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.miofeather.neoctm.api.client.QuadProcessor;
import com.miofeather.neoctm.client.config.NeoCtmConfig;
import com.miofeather.neoctm.client.render.SimpleQuadEmitter;
import com.miofeather.neoctm.client.resource.CustomBlockLayers;
import com.miofeather.neoctm.impl.client.ProcessingContextImpl;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class CtmBakedModel extends BakedModelWrapper<BakedModel> {
	public static final int PASSES = 4;
	private static final ModelProperty<CtmModelData> CTM_MODEL_DATA = new ModelProperty<>();

	protected final BlockState defaultState;
	protected volatile Function<TextureAtlasSprite, QuadProcessors.Slice> defaultSliceFunc;

	public CtmBakedModel(BakedModel wrapped, BlockState defaultState) {
		super(wrapped);
		this.defaultState = defaultState;
	}

	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
		ModelData parentData = originalModel.getModelData(level, pos, state, modelData);
		return parentData.derive().with(CTM_MODEL_DATA, new CtmModelData(level, pos.immutable(), state)).build();
	}

	@Override
	public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
		if (!CustomBlockLayers.isEmpty() && NeoCtmConfig.INSTANCE.customBlockLayers.get()) {
			RenderType layer = CustomBlockLayers.getLayer(state);
			if (layer != null) {
				return ChunkRenderTypeSet.of(layer);
			}
		}
		return originalModel.getRenderTypes(state, rand, data);
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData modelData, @Nullable RenderType renderType) {
		List<BakedQuad> quads = originalModel.getQuads(state, side, rand, modelData, renderType);
		if (quads.isEmpty() || !NeoCtmConfig.INSTANCE.connectedTextures.get()) {
			return quads;
		}

		CtmModelData data = modelData.get(CTM_MODEL_DATA);
		if (data == null) {
			return quads;
		}

		BlockState worldState = data.state();
		BlockState renderState = state == null ? worldState : state;
		BlockState appearanceState = renderState.getAppearance(data.level(), data.pos(), Direction.DOWN, worldState, data.pos());
		Function<TextureAtlasSprite, QuadProcessors.Slice> sliceFunc = getSliceFunc(appearanceState);
		Supplier<RandomSource> randomSupplier = () -> rand;
		ProcessingContextImpl processingContext = new ProcessingContextImpl();
		processingContext.prepare();

		List<BakedQuad> result = new ArrayList<>(quads.size());
		for (BakedQuad quad : quads) {
			SimpleQuadEmitter mutableQuad = new SimpleQuadEmitter().copyFrom(quad);
			if (transform(mutableQuad, data.level(), appearanceState, renderState, data.pos(), randomSupplier, processingContext, sliceFunc)) {
				result.add(mutableQuad.toBakedQuad());
			}
		}

		SimpleQuadEmitter extraEmitter = new SimpleQuadEmitter() {
			@Override
			public void emit() {
				result.add(toBakedQuad());
				super.emit();
			}
		};
		processingContext.outputTo(extraEmitter);
		processingContext.reset();
		return result;
	}

	private boolean transform(SimpleQuadEmitter quad, BlockAndTintGetter blockView, BlockState appearanceState, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, ProcessingContextImpl processingContext, Function<TextureAtlasSprite, QuadProcessors.Slice> sliceFunc) {
		for (int pass = 0; pass < PASSES; pass++) {
			Boolean result = transformOnce(quad, blockView, appearanceState, state, pos, randomSupplier, pass, processingContext, sliceFunc);
			if (result != null) {
				return result;
			}
		}
		return true;
	}

	private Boolean transformOnce(SimpleQuadEmitter quad, BlockAndTintGetter blockView, BlockState appearanceState, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, int pass, ProcessingContextImpl processingContext, Function<TextureAtlasSprite, QuadProcessors.Slice> sliceFunc) {
		TextureAtlasSprite sprite = quad.sprite();
		QuadProcessors.Slice slice = sliceFunc.apply(sprite);
		QuadProcessor[] processors = pass == 0 ? slice.processors() : slice.multipassProcessors();
		for (QuadProcessor processor : processors) {
			QuadProcessor.ProcessingResult result = processor.processQuad(quad, sprite, blockView, appearanceState, state, pos, randomSupplier, pass, processingContext);
			if (result == QuadProcessor.ProcessingResult.NEXT_PROCESSOR) {
				continue;
			}
			if (result == QuadProcessor.ProcessingResult.NEXT_PASS) {
				return null;
			}
			if (result == QuadProcessor.ProcessingResult.STOP) {
				return true;
			}
			if (result == QuadProcessor.ProcessingResult.DISCARD) {
				return false;
			}
		}
		return true;
	}

	protected Function<TextureAtlasSprite, QuadProcessors.Slice> getSliceFunc(BlockState state) {
		if (state == defaultState) {
			Function<TextureAtlasSprite, QuadProcessors.Slice> sliceFunc = defaultSliceFunc;
			if (sliceFunc == null) {
				synchronized (this) {
					sliceFunc = defaultSliceFunc;
					if (sliceFunc == null) {
						sliceFunc = QuadProcessors.getCache(state);
						defaultSliceFunc = sliceFunc;
					}
				}
			}
			return sliceFunc;
		}
		return QuadProcessors.getCache(state);
	}

	private record CtmModelData(BlockAndTintGetter level, BlockPos pos, BlockState state) {
	}
}
