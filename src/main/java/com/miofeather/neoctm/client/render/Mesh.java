package com.miofeather.neoctm.client.render;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;

public class Mesh {
	private final List<BakedQuad> quads;

	public Mesh(List<BakedQuad> quads) {
		this.quads = List.copyOf(quads);
	}

	public void outputTo(QuadEmitter emitter) {
		for (BakedQuad quad : quads) {
			if (emitter instanceof SimpleQuadEmitter simple) {
				simple.copyFrom(quad).emit();
			}
		}
	}
}
