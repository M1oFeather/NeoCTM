package com.miofeather.neoctm.client.model;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.miofeather.neoctm.client.config.NeoCtmConfig;
import com.miofeather.neoctm.client.render.SimpleQuadEmitter;
import com.miofeather.neoctm.client.resource.EmissiveSpriteRegistry;
import com.miofeather.neoctm.client.util.QuadUtil;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class EmissiveBakedModel extends BakedModelWrapper<BakedModel> {
	public EmissiveBakedModel(BakedModel wrapped) {
		super(wrapped);
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
		return addEmissiveQuads(originalModel.getQuads(state, side, rand));
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData modelData, @Nullable RenderType renderType) {
		return addEmissiveQuads(originalModel.getQuads(state, side, rand, modelData, renderType));
	}

	private List<BakedQuad> addEmissiveQuads(List<BakedQuad> quads) {
		if (quads.isEmpty() || !NeoCtmConfig.INSTANCE.emissiveTextures.get() || EmissiveSpriteRegistry.isEmpty()) {
			return quads;
		}

		List<BakedQuad> result = null;
		for (BakedQuad quad : quads) {
			TextureAtlasSprite emissiveSprite = EmissiveSpriteRegistry.getEmissiveSprite(quad.getSprite());
			if (emissiveSprite == null) {
				continue;
			}
			if (result == null) {
				result = new ArrayList<>(quads.size() + 1);
				result.addAll(quads);
			}
			result.add(createEmissiveQuad(quad, emissiveSprite));
		}
		return result == null ? quads : result;
	}

	private static BakedQuad createEmissiveQuad(BakedQuad quad, TextureAtlasSprite emissiveSprite) {
		SimpleQuadEmitter emitter = new SimpleQuadEmitter()
				.copyFrom(quad)
				.shade(false)
				.ambientOcclusion(false)
				.lightmapAll(LightTexture.FULL_BRIGHT);
		QuadUtil.interpolate(emitter, quad.getSprite(), emissiveSprite);
		emitter.sprite(emissiveSprite);
		return emitter.toBakedQuad();
	}
}
