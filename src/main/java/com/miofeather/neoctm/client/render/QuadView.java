package com.miofeather.neoctm.client.render;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

public interface QuadView {
	float x(int vertexIndex);

	float y(int vertexIndex);

	float z(int vertexIndex);

	default float posByIndex(int vertexIndex, int coordinateIndex) {
		return switch (coordinateIndex) {
			case 0 -> x(vertexIndex);
			case 1 -> y(vertexIndex);
			case 2 -> z(vertexIndex);
			default -> throw new IndexOutOfBoundsException(coordinateIndex);
		};
	}

	int color(int vertexIndex);

	int lightmap(int vertexIndex);

	float u(int vertexIndex);

	float v(int vertexIndex);

	boolean hasNormal(int vertexIndex);

	float normalX(int vertexIndex);

	float normalY(int vertexIndex);

	float normalZ(int vertexIndex);

	Direction lightFace();

	Direction cullFace();

	TextureAtlasSprite sprite();
}
