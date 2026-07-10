package com.miofeather.neoctm.client.mixin;

import com.miofeather.neoctm.client.resource.ConnectedGlassCulling;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HalfTransparentBlock.class)
public class HalfTransparentBlockMixin {
	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
	private void neoctm$skipConnectedGlassRendering(BlockState state, BlockState adjacentState, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (ConnectedGlassCulling.shouldCullConnectedGlassFace(state, adjacentState)) {
			cir.setReturnValue(true);
		}
	}
}