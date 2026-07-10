package com.miofeather.neoctm.client.config;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.miofeather.neoctm.client.NeoCtmClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class NeoCtmConfigScreen extends Screen {
	private static final int PANEL_WIDTH = 420;
	private static final int SIDE_PADDING = 18;
	private static final int LINE_HEIGHT = 11;
	private static final int TEXT = 0xE6E6E6;
	private static final int MUTED_TEXT = 0xA0A0A0;
	private static final int ACCENT = 0x69D6FF;
	private static final int PANEL = 0xAA101820;
	private static final int PANEL_BORDER = 0xAA33495C;

	private final Screen parent;
	private final NeoCtmConfig config;

	private List<Value<?>> values = List.of();

	public NeoCtmConfigScreen(Screen parent, NeoCtmConfig config) {
		super(Component.translatable(getTranslationKey("title")));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		Value<Boolean> connectedTextures = Value.of(config.connectedTextures, Value.Flag.RELOAD_WORLD_RENDERER);
		Value<Boolean> emissiveTextures = Value.of(config.emissiveTextures, Value.Flag.RELOAD_WORLD_RENDERER);
		Value<Boolean> customBlockLayers = Value.of(config.customBlockLayers, Value.Flag.RELOAD_WORLD_RENDERER);
		values = List.of(connectedTextures, emissiveTextures, customBlockLayers);

		int panelX = panelX();
		int buttonY = Math.min(height - 88, 214);
		int buttonWidth = Math.max(120, (PANEL_WIDTH - SIDE_PADDING * 2 - 12) / 2);

		addRenderableWidget(startBooleanValueButton(connectedTextures)
				.bounds(panelX + SIDE_PADDING, buttonY, buttonWidth, 20)
				.build());
		addRenderableWidget(startBooleanValueButton(emissiveTextures)
				.bounds(panelX + SIDE_PADDING + buttonWidth + 12, buttonY, buttonWidth, 20)
				.build());
		addRenderableWidget(startBooleanValueButton(customBlockLayers)
				.bounds(panelX + SIDE_PADDING, buttonY + 24, buttonWidth, 20)
				.build());

		addRenderableWidget(Button.builder(Component.translatable(getTranslationKey("save")),
				button -> {
					saveValues();
					onClose();
				})
				.bounds(width / 2 - 154, height - 34, 150, 20)
				.build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
				.bounds(width / 2 + 4, height - 34, 150, 20)
				.build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		renderBackground(graphics, mouseX, mouseY, delta);
		drawPanel(graphics);
		super.render(graphics, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	private void drawPanel(GuiGraphics graphics) {
		int panelX = panelX();
		int panelY = 24;
		int panelHeight = Math.max(210, Math.min(height - 70, 260));
		int contentX = panelX + SIDE_PADDING;
		int contentWidth = PANEL_WIDTH - SIDE_PADDING * 2;
		int y = panelY + 16;

		graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + panelHeight, PANEL);
		graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 1, PANEL_BORDER);
		graphics.fill(panelX, panelY + panelHeight - 1, panelX + PANEL_WIDTH, panelY + panelHeight, PANEL_BORDER);
		graphics.fill(panelX, panelY, panelX + 1, panelY + panelHeight, PANEL_BORDER);
		graphics.fill(panelX + PANEL_WIDTH - 1, panelY, panelX + PANEL_WIDTH, panelY + panelHeight, PANEL_BORDER);

		graphics.drawCenteredString(font, title, width / 2, y, 0xFFFFFF);
		y += 20;
		y = drawWrapped(graphics, Component.translatable(getTranslationKey("summary")), contentX, y, contentWidth, TEXT);
		y += 8;
		graphics.drawString(font, Component.translatable(getTranslationKey("runtime")), contentX, y, ACCENT);
		y += LINE_HEIGHT + 2;
		y = drawWrapped(graphics, Component.translatable(getTranslationKey("runtime.detail"), NeoCtmClient.ID), contentX, y, contentWidth, MUTED_TEXT);
		y += 8;
		graphics.drawString(font, Component.translatable(getTranslationKey("packs")), contentX, y, ACCENT);
		y += LINE_HEIGHT + 2;
		y = drawPackLine(graphics, "default", contentX, y, contentWidth);
		y = drawPackLine(graphics, "glass_pane_culling_fix", contentX, y, contentWidth);
		y = drawPackLine(graphics, "connected_glass_all_colors", contentX, y, contentWidth);
		y += 6;
		graphics.drawString(font, Component.translatable(getTranslationKey("toggles")), contentX, y, ACCENT);
	}

	private int drawPackLine(GuiGraphics graphics, String packKey, int x, int y, int width) {
		Component line = Component.translatable(getTranslationKey("pack_line"),
				Component.translatable("resourcePack.neoctm." + packKey + ".name"),
				Component.translatable("resourcePack.neoctm." + packKey + ".description"));
		return drawWrapped(graphics, line, x, y, width, MUTED_TEXT);
	}

	private int drawWrapped(GuiGraphics graphics, Component component, int x, int y, int width, int color) {
		graphics.drawWordWrap(font, component, x, y, width, color);
		return y + font.wordWrapHeight(component, width) + 2;
	}

	private int panelX() {
		return Math.max(10, width / 2 - PANEL_WIDTH / 2);
	}

	private void saveValues() {
		EnumSet<Value.Flag> flags = EnumSet.noneOf(Value.Flag.class);

		for (Value<?> value : values) {
			if (value.isChanged()) {
				value.saveToOption();
				flags.addAll(value.getFlags());
			}
		}

		config.save();

		for (Value.Flag flag : flags) {
			flag.onSave();
		}
	}

	private static String getTranslationKey(String optionKey) {
		return "options.neoctm." + optionKey;
	}

	private static String getTooltipKey(String translationKey) {
		return translationKey + ".tooltip";
	}

	private Button.Builder startBooleanValueButton(Value<Boolean> value) {
		String translationKey = getTranslationKey(value.getOption().getKey());
		Component optionName = Component.translatable(translationKey);
		Component tooltipText = Component.translatable(getTooltipKey(translationKey));

		return Button.builder(CommonComponents.optionNameValue(optionName, CommonComponents.optionStatus(value.get())),
				button -> {
					boolean newValue = !value.get();
					value.set(newValue);
					Component valueText = CommonComponents.optionStatus(newValue);
					if (value.isChanged()) {
						valueText = valueText.copy().withStyle(style -> style.withBold(true));
					}
					button.setMessage(CommonComponents.optionNameValue(optionName, valueText));
				})
				.tooltip(Tooltip.create(tooltipText));
	}

	private static class Value<T> {
		private final Option<T> option;
		private final Set<Flag> flags;
		private final T originalValue;
		private T value;

		public Value(Option<T> option, Set<Flag> flags) {
			this.option = option;
			this.flags = flags;
			originalValue = this.option.get();
			value = originalValue;
		}

		public static <T> Value<T> of(Option<T> option, Flag... flags) {
			EnumSet<Flag> flagSet = EnumSet.noneOf(Flag.class);
			Collections.addAll(flagSet, flags);
			return new Value<>(option, flagSet);
		}

		public Option<T> getOption() {
			return option;
		}

		public Set<Flag> getFlags() {
			return flags;
		}

		public T get() {
			return value;
		}

		public void set(T value) {
			this.value = value;
		}

		public boolean isChanged() {
			return !value.equals(originalValue);
		}

		public void saveToOption() {
			option.set(value);
		}

		public enum Flag {
			RELOAD_WORLD_RENDERER {
				@Override
				public void onSave() {
					Minecraft minecraft = Minecraft.getInstance();
					if (minecraft.levelRenderer != null) {
						minecraft.levelRenderer.allChanged();
					}
				}
			};

			public abstract void onSave();
		}
	}
}
