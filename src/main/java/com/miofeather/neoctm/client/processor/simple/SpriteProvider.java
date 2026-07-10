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

public interface SpriteProvider {
	@Nullable
	TextureAtlasSprite getSprite(QuadView quad, TextureAtlasSprite TextureAtlasSprite, BlockAndTintGetter blockView, BlockState appearanceState, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, ProcessingDataProvider dataProvider);

	interface Factory<T extends BaseCtmProperties> {
		SpriteProvider createSpriteProvider(TextureAtlasSprite[] sprites, T properties);

		int getTextureAmount(T properties);
	}
}

