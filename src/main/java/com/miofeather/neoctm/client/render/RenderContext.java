package com.miofeather.neoctm.client.render;

import net.minecraft.core.Direction;

public interface RenderContext {
	interface QuadTransform {
		boolean transform(MutableQuadView quad);
	}

	default boolean isFaceCulled(Direction face) {
		return false;
	}

	default QuadEmitter getEmitter() {
		return new SimpleQuadEmitter();
	}

	default void pushTransform(QuadTransform transform) {
	}

	default void popTransform() {
	}
}
