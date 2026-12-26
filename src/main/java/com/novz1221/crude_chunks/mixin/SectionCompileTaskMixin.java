package com.novz1221.crude_chunks.mixin;

import com.mojang.blaze3d.vertex.VertexSorting;
import com.novz1221.crude_chunks.CrudeChunkState;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Enables the 4x4x4 block-view downsampling only while compiling a section that is
 * still in its temporary coarse LOD window. Runs on the compile worker thread.
 */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$CompileTask")
public abstract class SectionCompileTaskMixin {

    @Unique
    private long crudychunks$sectionNode = -1L;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void crudychunks$captureNode(
            SectionRenderDispatcher.RenderSection section,
            RenderSectionRegion region,
            boolean isRebuild,
            CallbackInfo ci
    ) {
        this.crudychunks$sectionNode = section.getSectionNode();
    }

    @Redirect(
            method = "doTask",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/chunk/SectionCompiler;compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;"
            )
    )
    private SectionCompiler.Results crudychunks$compileWithLod(
            SectionCompiler compiler,
            SectionPos pos,
            RenderSectionRegion region,
            VertexSorting sorting,
            SectionBufferBuilderPack pack
    ) {
        boolean crude = CrudeChunkState.isCrude(this.crudychunks$sectionNode);
        CrudeChunkState.DOWNSAMPLE.set(crude);
        try {
            return compiler.compile(pos, region, sorting, pack);
        } finally {
            CrudeChunkState.DOWNSAMPLE.set(false);
        }
    }
}
