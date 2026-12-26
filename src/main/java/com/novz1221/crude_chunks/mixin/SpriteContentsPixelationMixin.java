package com.novz1221.crude_chunks.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.novz1221.crude_chunks.SpritePixelator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Pixelates block sprites before SpriteContents builds mip levels and animation
 * frames, so the entire atlas (vanilla or Sodium) uses the coarse textures.
 */
@Mixin(SpriteContents.class)
public class SpriteContentsPixelationMixin {

    @ModifyVariable(
            method = "<init>(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private static NativeImage crudychunks$pixelateSprite(NativeImage image, Identifier name) {
        return SpritePixelator.pixelate(name, image);
    }
}
