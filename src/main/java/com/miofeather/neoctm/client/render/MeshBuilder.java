package com.miofeather.neoctm.client.render;

public class MeshBuilder {
	private final SimpleQuadEmitter emitter = new SimpleQuadEmitter();

	public QuadEmitter getEmitter() {
		return emitter;
	}

	public Mesh build() {
		Mesh mesh = new Mesh(emitter.drain());
		return mesh;
	}
}
