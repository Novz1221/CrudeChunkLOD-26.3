package com.novz1221.crude_chunks.mixin;

import com.novz1221.crude_chunks.CrudeChunkState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SectionUpdateRenderState;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * When the coarse LOD window expires, enqueue a normal full-detail recompile for
 * each still-loaded section using a fresh RenderSectionRegion snapshot.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererLodMixin {

    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Inject(method = "compileSections", at = @At("HEAD"))
    private void crudychunks$restoreExpiredSections(CameraRenderState cameraRenderState, CallbackInfo ci) {
        CrudeChunkState.tickTeleportDetection();

        List<Long> expired = CrudeChunkState.consumeExpired();
        if (expired.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        LevelRenderer self = (LevelRenderer) (Object) this;
        if (mc.level == null || self.viewArea() == null) return;

        RenderRegionCache regionCache = new RenderRegionCache();
        for (long node : expired) {
            SectionPos pos = SectionPos.of(node);
            if (self.viewArea().getRenderSectionAt(pos.center()) == null) continue;
            RenderSectionRegion region = regionCache.createRegion(mc.level, node);
            levelRenderState.sectionUpdateRenderStates.add(
                    new SectionUpdateRenderState(node, false, region)
            );
        }
    }
}
