package com.novz1221.crude_chunks.mixin;

import com.novz1221.crude_chunks.CrudeChunkState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every newly assigned render section (chunk load, view border growth, teleport,
 * dimension change) starts in the temporary coarse LOD state.
 */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection")
public abstract class RenderSectionLifecycleMixin {

    @Shadow
    private volatile long sectionNode;

    @Inject(method = "setSectionNode", at = @At("TAIL"))
    private void crudychunks$markNewSection(long sectionNode, CallbackInfo ci) {
        CrudeChunkState.markCrude(sectionNode);
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void crudychunks$forgetSection(CallbackInfo ci) {
        CrudeChunkState.unmarkCrude(this.sectionNode);
    }
}
