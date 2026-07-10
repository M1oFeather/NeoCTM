package com.miofeather.neoctm.client;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.miofeather.neoctm.api.client.CachingPredicates;
import com.miofeather.neoctm.api.client.CtmLoader;
import com.miofeather.neoctm.api.client.CtmLoaderRegistry;
import com.miofeather.neoctm.api.client.CtmProperties;
import com.miofeather.neoctm.api.client.QuadProcessor;
import com.miofeather.neoctm.client.processor.BaseCachingPredicates;
import com.miofeather.neoctm.client.processor.CompactCtmQuadProcessor;
import com.miofeather.neoctm.client.processor.ProcessingDataKeys;
import com.miofeather.neoctm.client.processor.TopQuadProcessor;
import com.miofeather.neoctm.client.processor.overlay.SimpleOverlayQuadProcessor;
import com.miofeather.neoctm.client.processor.overlay.StandardOverlayQuadProcessor;
import com.miofeather.neoctm.client.processor.simple.CtmSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.FixedSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.HorizontalSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.HorizontalVerticalSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.RandomSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.RepeatSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.SimpleQuadProcessor;
import com.miofeather.neoctm.client.processor.simple.VerticalHorizontalSpriteProvider;
import com.miofeather.neoctm.client.processor.simple.VerticalSpriteProvider;
import com.miofeather.neoctm.client.properties.BaseCtmProperties;
import com.miofeather.neoctm.client.properties.CompactConnectingCtmProperties;
import com.miofeather.neoctm.client.properties.ConnectingCtmProperties;
import com.miofeather.neoctm.client.properties.OrientedConnectingCtmProperties;
import com.miofeather.neoctm.client.properties.PropertiesParsingHelper;
import com.miofeather.neoctm.client.properties.RandomCtmProperties;
import com.miofeather.neoctm.client.properties.RepeatCtmProperties;
import com.miofeather.neoctm.client.properties.TileAmountValidator;
import com.miofeather.neoctm.client.properties.overlay.BaseOverlayCtmProperties;
import com.miofeather.neoctm.client.properties.overlay.OrientedConnectingOverlayCtmProperties;
import com.miofeather.neoctm.client.properties.overlay.RandomOverlayCtmProperties;
import com.miofeather.neoctm.client.properties.overlay.RepeatOverlayCtmProperties;
import com.miofeather.neoctm.client.properties.overlay.StandardOverlayCtmProperties;
import com.miofeather.neoctm.client.resource.CtmPropertiesReloadListener;
import com.miofeather.neoctm.client.resource.CustomBlockLayers;
import com.miofeather.neoctm.client.resource.ModelWrappingHandler;
import com.miofeather.neoctm.client.resource.OptifineDirectorySpriteSource;
import com.miofeather.neoctm.client.util.biome.BiomeHolderManager;
import com.miofeather.neoctm.impl.client.ProcessingDataKeyRegistryImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(NeoCtmClient.ID)
public class NeoCtmClient {
	public static final String ID = "neoctm";
	public static final String NAME = "NeoCTM";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	public NeoCtmClient(IEventBus modBus) {
		if (FMLEnvironment.dist != Dist.CLIENT) {
			LOGGER.info("Skipping NeoCTM client initialization on {}", FMLEnvironment.dist);
			return;
		}

		registerProcessingDataKeys();
		BiomeHolderManager.init();
		registerLoaders();
		logRendererCompat();
		registerConfigScreen();

		modBus.addListener(this::addPackFinders);
		modBus.addListener(this::registerClientReloadListeners);
		modBus.addListener(this::registerSpriteSourceTypes);
		modBus.addListener(this::modifyBakingResult);
		LOGGER.info("Loaded native NeoForge NeoCTM");
	}

	private void addPackFinders(AddPackFindersEvent event) {
		event.addPackFinders(asId("resourcepacks/default"), PackType.CLIENT_RESOURCES, Component.translatable("resourcePack.neoctm.default.name"), PackSource.BUILT_IN, true, Pack.Position.TOP);
		event.addPackFinders(asId("resourcepacks/glass_pane_culling_fix"), PackType.CLIENT_RESOURCES, Component.translatable("resourcePack.neoctm.glass_pane_culling_fix.name"), PackSource.BUILT_IN, false, Pack.Position.TOP);
		event.addPackFinders(asId("resourcepacks/connected_glass_all_colors"), PackType.CLIENT_RESOURCES, Component.translatable("resourcePack.neoctm.connected_glass_all_colors.name"), PackSource.BUILT_IN, false, Pack.Position.TOP);
	}

	private void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener(CtmPropertiesReloadListener.INSTANCE);
		event.registerReloadListener(CustomBlockLayers.ReloadListener.INSTANCE);
	}

	private void registerSpriteSourceTypes(RegisterSpriteSourceTypesEvent event) {
		event.register(asId("optifine_directory"), OptifineDirectorySpriteSource.TYPE);
	}

	private void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
		ModelWrappingHandler.onModifyBakingResult(event);
	}

	private static void registerConfigScreen() {
		try {
			Class.forName("com.miofeather.neoctm.client.NeoCtmClientUi")
					.getMethod("registerConfigScreen")
					.invoke(null);
		} catch (ReflectiveOperationException e) {
			LOGGER.error("Failed to register NeoCTM config screen", e);
		}
	}

	private static void logRendererCompat() {
		ModList modList = ModList.get();
		List<String> detected = new ArrayList<>();
		if (modList.isLoaded("sodium")) {
			detected.add("Sodium");
		}
		if (modList.isLoaded("embeddium")) {
			detected.add("Embeddium");
		}
		if (modList.isLoaded("rubidium")) {
			detected.add("Rubidium");
		}
		if (!detected.isEmpty()) {
			LOGGER.info("Detected {}. NeoCTM will use its native NeoForge baked-model CTM path without a hard renderer dependency.", String.join(", ", detected));
		}
	}

	private static void registerProcessingDataKeys() {
		ProcessingDataKeys.init();
		ProcessingDataKeyRegistryImpl.INSTANCE.init();
	}

	private static void registerLoaders() {
		CtmLoaderRegistry registry = CtmLoaderRegistry.get();
		CtmLoader<?> loader;

		loader = createLoader(
				OrientedConnectingCtmProperties::new,
				new TileAmountValidator.AtLeast<>(47),
				new SimpleQuadProcessor.Factory<>(new CtmSpriteProvider.Factory())
		);
		registry.registerLoader("ctm", loader);
		registry.registerLoader("glass", loader);

		loader = createLoader(
				CompactConnectingCtmProperties::new,
				new TileAmountValidator.AtLeast<>(5),
				new CompactCtmQuadProcessor.Factory(),
				false
		);
		registry.registerLoader("ctm_compact", loader);

		loader = createLoader(
				OrientedConnectingCtmProperties::new,
				new TileAmountValidator.Exactly<>(4),
				new SimpleQuadProcessor.Factory<>(new HorizontalSpriteProvider.Factory())
		);
		registry.registerLoader("horizontal", loader);
		registry.registerLoader("bookshelf", loader);

		loader = createLoader(
				OrientedConnectingCtmProperties::new,
				new TileAmountValidator.Exactly<>(4),
				new SimpleQuadProcessor.Factory<>(new VerticalSpriteProvider.Factory())
		);
		registry.registerLoader("vertical", loader);

		loader = createLoader(
				OrientedConnectingCtmProperties::new,
				new TileAmountValidator.Exactly<>(7),
				new SimpleQuadProcessor.Factory<>(new HorizontalVerticalSpriteProvider.Factory())
		);
		registry.registerLoader("horizontal+vertical", loader);
		registry.registerLoader("h+v", loader);

		loader = createLoader(
				OrientedConnectingCtmProperties::new,
				new TileAmountValidator.Exactly<>(7),
				new SimpleQuadProcessor.Factory<>(new VerticalHorizontalSpriteProvider.Factory())
		);
		registry.registerLoader("vertical+horizontal", loader);
		registry.registerLoader("v+h", loader);

		loader = createLoader(
				ConnectingCtmProperties::new,
				new TileAmountValidator.Exactly<>(1),
				new TopQuadProcessor.Factory()
		);
		registry.registerLoader("top", loader);

		loader = createLoader(
				RandomCtmProperties::new,
				new SimpleQuadProcessor.Factory<>(new RandomSpriteProvider.Factory())
		);
		registry.registerLoader("random", loader);

		loader = createLoader(
				RepeatCtmProperties::new,
				new RepeatCtmProperties.Validator<>(),
				new SimpleQuadProcessor.Factory<>(new RepeatSpriteProvider.Factory())
		);
		registry.registerLoader("repeat", loader);

		loader = createLoader(
				BaseCtmProperties::new,
				new TileAmountValidator.Exactly<>(1),
				new SimpleQuadProcessor.Factory<>(new FixedSpriteProvider.Factory())
		);
		registry.registerLoader("fixed", loader);

		loader = createLoader(
				StandardOverlayCtmProperties::new,
				new TileAmountValidator.AtLeast<>(17),
				new StandardOverlayQuadProcessor.Factory()
		);
		registry.registerLoader("overlay", loader);

		loader = createLoader(
				OrientedConnectingOverlayCtmProperties::new,
				new TileAmountValidator.AtLeast<>(47),
				new SimpleOverlayQuadProcessor.Factory<>(new CtmSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_ctm", loader);

		loader = createLoader(
				RandomOverlayCtmProperties::new,
				new SimpleOverlayQuadProcessor.Factory<>(new RandomSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_random", loader);

		loader = createLoader(
				RepeatOverlayCtmProperties::new,
				new RepeatCtmProperties.Validator<>(),
				new SimpleOverlayQuadProcessor.Factory<>(new RepeatSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_repeat", loader);

		loader = createLoader(
				BaseOverlayCtmProperties::new,
				new TileAmountValidator.Exactly<>(1),
				new SimpleOverlayQuadProcessor.Factory<>(new FixedSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_fixed", loader);

		loader = createCustomLoader(
				OrientedConnectingOverlayCtmProperties::new,
				new TileAmountValidator.Exactly<>(4),
				new SimpleOverlayQuadProcessor.Factory<>(new HorizontalSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_horizontal", loader);

		loader = createCustomLoader(
				OrientedConnectingOverlayCtmProperties::new,
				new TileAmountValidator.Exactly<>(4),
				new SimpleOverlayQuadProcessor.Factory<>(new VerticalSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_vertical", loader);

		loader = createCustomLoader(
				OrientedConnectingOverlayCtmProperties::new,
				new TileAmountValidator.Exactly<>(7),
				new SimpleOverlayQuadProcessor.Factory<>(new HorizontalVerticalSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_horizontal+vertical", loader);
		registry.registerLoader("overlay_h+v", loader);

		loader = createCustomLoader(
				OrientedConnectingOverlayCtmProperties::new,
				new TileAmountValidator.Exactly<>(7),
				new SimpleOverlayQuadProcessor.Factory<>(new VerticalHorizontalSpriteProvider.Factory())
		);
		registry.registerLoader("overlay_vertical+horizontal", loader);
		registry.registerLoader("overlay_v+h", loader);
	}

	private static <T extends CtmProperties> CtmLoader<T> createLoader(CtmProperties.Factory<T> propertiesFactory, QuadProcessor.Factory<T> processorFactory, CachingPredicates.Factory<T> predicatesFactory) {
		return new CtmLoader<>() {
			@Override
			public CtmProperties.Factory<T> getPropertiesFactory() {
				return propertiesFactory;
			}

			@Override
			public QuadProcessor.Factory<T> getProcessorFactory() {
				return processorFactory;
			}

			@Override
			public CachingPredicates.Factory<T> getPredicatesFactory() {
				return predicatesFactory;
			}
		};
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createLoader(CtmProperties.Factory<T> propertiesFactory, TileAmountValidator<T> validator, QuadProcessor.Factory<T> processorFactory, boolean isValidForMultipass) {
		return createLoader(wrapWithOptifineOnlyCheck(TileAmountValidator.wrapFactory(BaseCtmProperties.wrapFactory(propertiesFactory), validator)), processorFactory, new BaseCachingPredicates.Factory<>(isValidForMultipass));
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createLoader(CtmProperties.Factory<T> propertiesFactory, TileAmountValidator<T> validator, QuadProcessor.Factory<T> processorFactory) {
		return createLoader(propertiesFactory, validator, processorFactory, true);
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createLoader(CtmProperties.Factory<T> propertiesFactory, QuadProcessor.Factory<T> processorFactory, boolean isValidForMultipass) {
		return createLoader(wrapWithOptifineOnlyCheck(BaseCtmProperties.wrapFactory(propertiesFactory)), processorFactory, new BaseCachingPredicates.Factory<>(isValidForMultipass));
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createLoader(CtmProperties.Factory<T> propertiesFactory, QuadProcessor.Factory<T> processorFactory) {
		return createLoader(propertiesFactory, processorFactory, true);
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createCustomLoader(CtmProperties.Factory<T> propertiesFactory, TileAmountValidator<T> validator, QuadProcessor.Factory<T> processorFactory, boolean isValidForMultipass) {
		return createLoader(TileAmountValidator.wrapFactory(BaseCtmProperties.wrapFactory(propertiesFactory), validator), processorFactory, new BaseCachingPredicates.Factory<>(isValidForMultipass));
	}

	private static <T extends BaseCtmProperties> CtmLoader<T> createCustomLoader(CtmProperties.Factory<T> propertiesFactory, TileAmountValidator<T> validator, QuadProcessor.Factory<T> processorFactory) {
		return createCustomLoader(propertiesFactory, validator, processorFactory, true);
	}

	private static <T extends CtmProperties> CtmProperties.Factory<T> wrapWithOptifineOnlyCheck(CtmProperties.Factory<T> factory) {
		return (properties, resourceId, pack, packPriority, resourceManager, method) -> {
			if (PropertiesParsingHelper.parseOptifineOnly(properties, resourceId)) {
				return null;
			}
			return factory.createProperties(properties, resourceId, pack, packPriority, resourceManager, method);
		};
	}

	public static ResourceLocation asId(String path) {
		return ResourceLocation.fromNamespaceAndPath(ID, path);
	}
}
