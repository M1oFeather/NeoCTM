package com.miofeather.neoctm.impl.client;

import org.jetbrains.annotations.Nullable;

import com.miofeather.neoctm.api.client.EmissiveSpriteApi;
import com.miofeather.neoctm.client.resource.EmissiveSpriteRegistry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class EmissiveSpriteApiImpl implements EmissiveSpriteApi {
	public static final EmissiveSpriteApiImpl INSTANCE = new EmissiveSpriteApiImpl();

	@Override
	@Nullable
	public TextureAtlasSprite getEmissiveSprite(TextureAtlasSprite TextureAtlasSprite) {
		return EmissiveSpriteRegistry.getEmissiveSprite(TextureAtlasSprite);
	}
}
