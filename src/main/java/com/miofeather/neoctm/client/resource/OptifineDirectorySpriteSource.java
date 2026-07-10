package com.miofeather.neoctm.client.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.miofeather.neoctm.client.NeoCtmClient;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public record OptifineDirectorySpriteSource(String sourcePath, String idPrefix, boolean emissive) implements SpriteSource {
	private static final MapCodec<OptifineDirectorySpriteSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("source").forGetter(OptifineDirectorySpriteSource::sourcePath),
			Codec.STRING.fieldOf("prefix").forGetter(OptifineDirectorySpriteSource::idPrefix),
			Codec.BOOL.optionalFieldOf("emissive", false).forGetter(OptifineDirectorySpriteSource::emissive)
	).apply(instance, OptifineDirectorySpriteSource::new));
	public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

	@Override
	public void run(ResourceManager resourceManager, Output output) {
		FileToIdConverter converter = new FileToIdConverter(sourcePath, ".png");
		var resources = converter.listMatchingResources(resourceManager);
		if (emissive) {
			addEmissiveSprites(resourceManager, output, converter, resources);
		} else {
			resources.forEach((path, resource) -> output.add(converter.fileToId(path).withPrefix(idPrefix), resource));
			NeoCtmClient.LOGGER.info("Added {} OptiFine CTM sprites from '{}'", resources.size(), sourcePath);
		}
	}

	@Override
	public SpriteSourceType type() {
		return TYPE;
	}

	private void addEmissiveSprites(ResourceManager resourceManager, Output output, FileToIdConverter converter, java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.server.packs.resources.Resource> resources) {
		EmissiveSpriteRegistry.clear();
		EmissiveSuffixLoader.load(resourceManager);
		String suffix = EmissiveSuffixLoader.getEmissiveSuffix();
		if (suffix == null || suffix.isBlank()) {
			return;
		}
		int count = 0;
		for (var entry : resources.entrySet()) {
			var id = converter.fileToId(entry.getKey()).withPrefix(idPrefix);
			String path = id.getPath();
			if (!path.endsWith(suffix)) {
				continue;
			}
			ResourceLocation baseId = id.withPath(path.substring(0, path.length() - suffix.length()));
			output.add(id, entry.getValue());
			EmissiveSpriteRegistry.register(baseId, id);
			count++;
		}
		NeoCtmClient.LOGGER.info("Added {} OptiFine emissive sprites with suffix '{}'", count, suffix);
	}
}
