package com.miofeather.neoctm.client.render;

public enum RendererAccess {
	INSTANCE;

	private final Renderer renderer = new Renderer();

	public Renderer getRenderer() {
		return renderer;
	}

	public static class Renderer {
		public MeshBuilder meshBuilder() {
			return new MeshBuilder();
		}

		public MaterialFinder materialFinder() {
			return new MaterialFinder();
		}
	}
}
