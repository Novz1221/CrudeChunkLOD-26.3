package com.novz1221.crude_chunks.mixin;

import com.novz1221.crude_chunks.CrudeChunksConfig;
import com.novz1221.crude_chunks.CrudeChunkState;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * Downsamples block/fluid lookups to 4x4x4 cells during coarse section compilation.
 * Vanilla's SectionCompiler, ModelBlockRenderer, FluidRenderer and texture atlas are
 * used unchanged, so the coarse mesh keeps vanilla block textures and stays GLES-safe.
 */
@Mixin(RenderSectionRegion.class)
public abstract class RenderSectionRegionMixin {

    @Unique
    private Map<Long, BlockState> crudychunks$cellCache;
    @Unique
    private boolean crudychunks$inDelegate;

    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    private void crudychunks$coarseBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (crudychunks$inDelegate || !CrudeChunkState.DOWNSAMPLE.get()) return;
        cir.setReturnValue(crudychunks$cellState(pos));
    }

    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void crudychunks$coarseFluidState(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
        if (crudychunks$inDelegate || !CrudeChunkState.DOWNSAMPLE.get()) return;
        cir.setReturnValue(crudychunks$cellState(pos).getFluidState());
    }

    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void crudychunks$skipBlockEntities(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
        if (CrudeChunkState.DOWNSAMPLE.get()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getBlockTint", at = @At("HEAD"), cancellable = true)
    private void crudychunks$coarseTint(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> cir) {
        if (crudychunks$inDelegate || !CrudeChunkState.DOWNSAMPLE.get()) return;
        int shift = CrudeChunksConfig.getInstance().getCellShift();
        BlockPos snapped = pos.offset(
                -(pos.getX() & ((1 << shift) - 1)),
                -(pos.getY() & ((1 << shift) - 1)),
                -(pos.getZ() & ((1 << shift) - 1))
        );
        crudychunks$inDelegate = true;
        try {
            cir.setReturnValue(((RenderSectionRegion) (Object) this).getBlockTint(snapped, resolver));
        } finally {
            crudychunks$inDelegate = false;
        }
    }

    @Unique
    private BlockState crudychunks$cellState(BlockPos pos) {
        if (crudychunks$cellCache == null) {
            crudychunks$cellCache = new HashMap<>();
        }
        int shift = CrudeChunksConfig.getInstance().getCellShift();
        int mask = (1 << shift) - 1;
        int cellX = pos.getX() >> shift;
        int cellY = pos.getY() >> shift;
        int cellZ = pos.getZ() >> shift;
        long key = SectionPos.asLong(cellX, cellY, cellZ);

        BlockState cached = crudychunks$cellCache.get(key);
        if (cached != null) return cached;

        int bx = cellX << shift;
        int by = cellY << shift;
        int bz = cellZ << shift;
        BlockState representative = Blocks.AIR.defaultBlockState();

        // Scan from the top of the cell downwards so surface blocks win.
        crudychunks$inDelegate = true;
        try {
            RenderSectionRegion self = (RenderSectionRegion) (Object) this;
            for (int dy = mask; dy >= 0 && representative.isAir(); dy--) {
                for (int dz = 0; dz <= mask && representative.isAir(); dz++) {
                    for (int dx = 0; dx <= mask && representative.isAir(); dx++) {
                        BlockState state = self.getBlockState(new BlockPos(bx + dx, by + dy, bz + dz));
                        if (!state.isAir()) {
                            representative = state;
                        }
                    }
                }
            }
        } finally {
            crudychunks$inDelegate = false;
        }

        crudychunks$cellCache.put(key, representative);
        return representative;
    }
}
