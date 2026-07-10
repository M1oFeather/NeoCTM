package com.miofeather.neoctm.client.render;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface MutableQuadView extends QuadView {
	void pos(int vertexIndex, float x, float y, float z);

	void color(int vertexIndex, int color);

	void lightmap(int vertexIndex, int light);

	void uv(int vertexIndex, float u, float v);

	void normal(int vertexIndex, float x, float y, float z);

	void sprite(TextureAtlasSprite sprite);
}
