package com.miofeather.neoctm.client.render;

public class MaterialFinder {
	private BlendMode blendMode = BlendMode.DEFAULT;

	public MaterialFinder clear() {
		blendMode = BlendMode.DEFAULT;
		return this;
	}

	public MaterialFinder blendMode(BlendMode blendMode) {
		this.blendMode = blendMode;
		return this;
	}

	public RenderMaterial find() {
		return new RenderMaterial(blendMode);
	}
}
