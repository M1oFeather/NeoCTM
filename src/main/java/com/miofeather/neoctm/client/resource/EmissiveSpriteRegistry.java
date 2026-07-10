package com.miofeather.neoctm.client.resource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public final class EmissiveSpriteRegistry {
	private static final Map<ResourceLocation, ResourceLocation> EMISSIVE_IDS = new ConcurrentHashMap<>();

	private EmissiveSpriteRegistry() {
	}

	public static void clear() {
		EMISSIVE_IDS.clear();
	}

	public static void register(ResourceLocation baseId, ResourceLocation emissiveId) {
		EMISSIVE_IDS.put(baseId, emissiveId);
	}

	public static boolean isEmpty() {
		return EMISSIVE_IDS.isEmpty();
	}

	@Nullable
	public static TextureAtlasSprite getEmissiveSprite(TextureAtlasSprite sprite) {
		ResourceLocation emissiveId = EMISSIVE_IDS.get(sprite.contents().name());
		if (emissiveId == null) {
			return null;
		}
		TextureAtlasSprite emissiveSprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(emissiveId);
		return emissiveSprite.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? null : emissiveSprite;
	}
}
