package com.miofeather.neoctm.client.resource;

import com.miofeather.neoctm.client.config.NeoCtmConfig;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ConnectedGlassCulling {
	public static final String ALL_COLOR_GLASS_PACK_ID = "connected_glass_all_colors";
	private static final Set<Block> CONNECTABLE_GLASS_BLOCKS = Set.of(
			Blocks.GLASS,
			Blocks.WHITE_STAINED_GLASS,
			Blocks.ORANGE_STAINED_GLASS,
			Blocks.MAGENTA_STAINED_GLASS,
			Blocks.LIGHT_BLUE_STAINED_GLASS,
			Blocks.YELLOW_STAINED_GLASS,
			Blocks.LIME_STAINED_GLASS,
			Blocks.PINK_STAINED_GLASS,
			Blocks.GRAY_STAINED_GLASS,
			Blocks.LIGHT_GRAY_STAINED_GLASS,
			Blocks.CYAN_STAINED_GLASS,
			Blocks.PURPLE_STAINED_GLASS,
			Blocks.BLUE_STAINED_GLASS,
			Blocks.BROWN_STAINED_GLASS,
			Blocks.GREEN_STAINED_GLASS,
			Blocks.RED_STAINED_GLASS,
			Blocks.BLACK_STAINED_GLASS
	);
	private static volatile boolean allColorGlassPackActive;

	private ConnectedGlassCulling() {
	}

	public static void setAllColorGlassPackActive(boolean active) {
		allColorGlassPackActive = active;
	}

	public static boolean shouldCullConnectedGlassFace(BlockState state, BlockState adjacentState) {
		return allColorGlassPackActive
				&& NeoCtmConfig.INSTANCE.connectedTextures.get()
				&& isConnectableGlass(state)
				&& isConnectableGlass(adjacentState);
	}

	private static boolean isConnectableGlass(BlockState state) {
		return CONNECTABLE_GLASS_BLOCKS.contains(state.getBlock());
	}
}
