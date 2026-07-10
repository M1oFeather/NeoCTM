package com.miofeather.neoctm.client.render;

public record RenderMaterial(BlendMode blendMode) {
	public static final RenderMaterial DEFAULT = new RenderMaterial(BlendMode.DEFAULT);
}
