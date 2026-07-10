package com.miofeather.neoctm.client.render;

import net.minecraft.core.Direction;

public interface QuadEmitter extends MutableQuadView {
	QuadEmitter copyFrom(QuadView quad);

	QuadEmitter square(Direction face, float left, float bottom, float right, float top, float depth);

	QuadEmitter color(int color0, int color1, int color2, int color3);

	QuadEmitter material(RenderMaterial material);

	void emit();
}
