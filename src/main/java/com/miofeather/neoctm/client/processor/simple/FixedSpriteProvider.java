package com.miofeather.neoctm.client.processor.simple;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.miofeather.neoctm.api.client.ProcessingDataProvider;
import com.miofeather.neoctm.client.properties.BaseCtmProperties;
import com.miofeather.neoctm.client.render.QuadView;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;

public class FixedSpriteProvider implements SpriteProvider {
	protected TextureAtlasSprite TextureAtlasSprite;

	public FixedSpriteProvider(TextureAtlasSprite TextureAtlasSprite) {
		this.TextureAtlasSprite = TextureAtlasSprite;
	}

	@Override
	@Nullable
	public TextureAtlasSprite getSprite(QuadView quad, TextureAtlasSprite TextureAtlasSprite, BlockAndTintGetter blockView, BlockState appearanceState, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, ProcessingDataProvider dataProvider) {
		return this.TextureAtlasSprite;
	}

	public static class Factory implements SpriteProvider.Factory<BaseCtmProperties> {
		@Override
		public SpriteProvider createSpriteProvider(TextureAtlasSprite[] sprites, BaseCtmProperties properties) {
			return new FixedSpriteProvider(sprites[0]);
		}

		@Override
		public int getTextureAmount(BaseCtmProperties properties) {
			return 1;
		}
	}
}

