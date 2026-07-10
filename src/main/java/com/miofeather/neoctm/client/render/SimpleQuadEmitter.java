package com.miofeather.neoctm.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.model.IQuadTransformer;

public class SimpleQuadEmitter implements QuadEmitter {
	private final List<BakedQuad> emitted = new ArrayList<>();
	private int[] vertices = new int[32];
	private int tintIndex = -1;
	private Direction direction = Direction.UP;
	private TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(TextureAtlas.LOCATION_BLOCKS);
	private boolean shade = true;
	private boolean ambientOcclusion = true;

	public SimpleQuadEmitter copyFrom(BakedQuad quad) {
		vertices = quad.getVertices().clone();
		tintIndex = quad.getTintIndex();
		direction = quad.getDirection();
		sprite = quad.getSprite();
		shade = quad.isShade();
		ambientOcclusion = quad.hasAmbientOcclusion();
		return this;
	}

	@Override
	public QuadEmitter copyFrom(QuadView quad) {
		direction = quad.lightFace();
		sprite = quad.sprite();
		for (int i = 0; i < 4; i++) {
			pos(i, quad.x(i), quad.y(i), quad.z(i));
			color(i, quad.color(i));
			lightmap(i, quad.lightmap(i));
			uv(i, quad.u(i), quad.v(i));
			if (quad.hasNormal(i)) {
				normal(i, quad.normalX(i), quad.normalY(i), quad.normalZ(i));
			} else {
				vertices[offset(i, IQuadTransformer.NORMAL)] = 0;
			}
		}
		return this;
	}

	public BakedQuad toBakedQuad() {
		int[] copy = vertices.clone();
		ClientHooks.fillNormal(copy, direction);
		return new BakedQuad(copy, tintIndex, direction, sprite, shade, ambientOcclusion);
	}

	public SimpleQuadEmitter tintIndex(int tintIndex) {
		this.tintIndex = tintIndex;
		return this;
	}

	public SimpleQuadEmitter shade(boolean shade) {
		this.shade = shade;
		return this;
	}

	public SimpleQuadEmitter ambientOcclusion(boolean ambientOcclusion) {
		this.ambientOcclusion = ambientOcclusion;
		return this;
	}

	public SimpleQuadEmitter lightmapAll(int light) {
		for (int i = 0; i < 4; i++) {
			lightmap(i, light);
		}
		return this;
	}

	public List<BakedQuad> drain() {
		List<BakedQuad> result = List.copyOf(emitted);
		emitted.clear();
		return result;
	}

	@Override
	public void emit() {
		emitted.add(toBakedQuad());
		vertices = new int[32];
		tintIndex = -1;
		shade = true;
		ambientOcclusion = true;
	}

	@Override
	public QuadEmitter square(Direction face, float left, float bottom, float right, float top, float depth) {
		direction = face;
		float min = depth;
		float max = 1.0f - depth;
		switch (face) {
			case DOWN -> {
				pos(0, left, min, top);
				pos(1, left, min, bottom);
				pos(2, right, min, bottom);
				pos(3, right, min, top);
			}
			case UP -> {
				pos(0, left, max, bottom);
				pos(1, left, max, top);
				pos(2, right, max, top);
				pos(3, right, max, bottom);
			}
			case NORTH -> {
				pos(0, right, top, min);
				pos(1, right, bottom, min);
				pos(2, left, bottom, min);
				pos(3, left, top, min);
			}
			case SOUTH -> {
				pos(0, left, top, max);
				pos(1, left, bottom, max);
				pos(2, right, bottom, max);
				pos(3, right, top, max);
			}
			case WEST -> {
				pos(0, min, top, left);
				pos(1, min, bottom, left);
				pos(2, min, bottom, right);
				pos(3, min, top, right);
			}
			case EAST -> {
				pos(0, max, top, right);
				pos(1, max, bottom, right);
				pos(2, max, bottom, left);
				pos(3, max, top, left);
			}
		}
		return this;
	}

	@Override
	public QuadEmitter color(int color0, int color1, int color2, int color3) {
		color(0, color0);
		color(1, color1);
		color(2, color2);
		color(3, color3);
		return this;
	}

	@Override
	public QuadEmitter material(RenderMaterial material) {
		return this;
	}

	@Override
	public float x(int vertexIndex) {
		return Float.intBitsToFloat(vertices[offset(vertexIndex, IQuadTransformer.POSITION)]);
	}

	@Override
	public float y(int vertexIndex) {
		return Float.intBitsToFloat(vertices[offset(vertexIndex, IQuadTransformer.POSITION + 1)]);
	}

	@Override
	public float z(int vertexIndex) {
		return Float.intBitsToFloat(vertices[offset(vertexIndex, IQuadTransformer.POSITION + 2)]);
	}

	@Override
	public int color(int vertexIndex) {
		return vertices[offset(vertexIndex, IQuadTransformer.COLOR)];
	}

	@Override
	public int lightmap(int vertexIndex) {
		return vertices[offset(vertexIndex, IQuadTransformer.UV2)];
	}

	@Override
	public float u(int vertexIndex) {
		return Float.intBitsToFloat(vertices[offset(vertexIndex, IQuadTransformer.UV0)]);
	}

	@Override
	public float v(int vertexIndex) {
		return Float.intBitsToFloat(vertices[offset(vertexIndex, IQuadTransformer.UV0 + 1)]);
	}

	@Override
	public boolean hasNormal(int vertexIndex) {
		return vertices[offset(vertexIndex, IQuadTransformer.NORMAL)] != 0;
	}

	@Override
	public float normalX(int vertexIndex) {
		return normalComponent(vertexIndex, 0);
	}

	@Override
	public float normalY(int vertexIndex) {
		return normalComponent(vertexIndex, 8);
	}

	@Override
	public float normalZ(int vertexIndex) {
		return normalComponent(vertexIndex, 16);
	}

	@Override
	public Direction lightFace() {
		return direction;
	}

	@Override
	public Direction cullFace() {
		return direction;
	}

	@Override
	public TextureAtlasSprite sprite() {
		return sprite;
	}

	@Override
	public void pos(int vertexIndex, float x, float y, float z) {
		vertices[offset(vertexIndex, IQuadTransformer.POSITION)] = Float.floatToRawIntBits(x);
		vertices[offset(vertexIndex, IQuadTransformer.POSITION + 1)] = Float.floatToRawIntBits(y);
		vertices[offset(vertexIndex, IQuadTransformer.POSITION + 2)] = Float.floatToRawIntBits(z);
	}

	@Override
	public void color(int vertexIndex, int color) {
		vertices[offset(vertexIndex, IQuadTransformer.COLOR)] = color;
	}

	@Override
	public void lightmap(int vertexIndex, int light) {
		vertices[offset(vertexIndex, IQuadTransformer.UV2)] = light;
	}

	@Override
	public void uv(int vertexIndex, float u, float v) {
		vertices[offset(vertexIndex, IQuadTransformer.UV0)] = Float.floatToRawIntBits(u);
		vertices[offset(vertexIndex, IQuadTransformer.UV0 + 1)] = Float.floatToRawIntBits(v);
	}

	@Override
	public void normal(int vertexIndex, float x, float y, float z) {
		int packed = (((byte) Math.round(x * 127)) & 0xFF)
				| ((((byte) Math.round(y * 127)) & 0xFF) << 8)
				| ((((byte) Math.round(z * 127)) & 0xFF) << 16);
		vertices[offset(vertexIndex, IQuadTransformer.NORMAL)] = packed;
	}

	@Override
	public void sprite(TextureAtlasSprite sprite) {
		this.sprite = sprite;
	}

	private static int offset(int vertexIndex, int elementOffset) {
		return vertexIndex * IQuadTransformer.STRIDE + elementOffset;
	}

	private float normalComponent(int vertexIndex, int shift) {
		int packed = vertices[offset(vertexIndex, IQuadTransformer.NORMAL)];
		return (byte) ((packed >> shift) & 0xFF) / 127.0f;
	}
}
