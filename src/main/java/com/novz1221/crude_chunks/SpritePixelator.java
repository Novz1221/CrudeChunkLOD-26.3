package com.novz1221.crude_chunks;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.Identifier;

/**
 * Downsamples block sprites to an N x N pixel grid (1 x 1 = one flat color per
 * block face). Works on the texture data itself, so it applies to both vanilla
 * and Sodium chunk renderers without touching GL state or shaders.
 */
public final class SpritePixelator {

    private SpritePixelator() {}

    public static NativeImage pixelate(Identifier name, NativeImage image) {
        CrudeChunksConfig config = CrudeChunksConfig.getInstance();
        int resolution = config.getTextureResolution();
        if (!config.pixelateBlocks || resolution >= 16) return image;
        if (config.pixelateOnlyBlocks && !name.getPath().startsWith("block/")) return image;

        int width = image.getWidth();
        int height = image.getHeight();
        int cell = Math.max(1, (int) Math.ceil(Math.max(width, height) / (double) resolution));

        for (int y0 = 0; y0 < height; y0 += cell) {
            for (int x0 = 0; x0 < width; x0 += cell) {
                int x1 = Math.min(x0 + cell, width);
                int y1 = Math.min(y0 + cell, height);
                long r = 0, g = 0, b = 0, a = 0;
                int count = 0;
                for (int y = y0; y < y1; y++) {
                    for (int x = x0; x < x1; x++) {
                        int pixel = image.getPixel(x, y);
                        a += (pixel >>> 24) & 0xFF;
                        r += (pixel >>> 16) & 0xFF;
                        g += (pixel >>> 8) & 0xFF;
                        b += pixel & 0xFF;
                        count++;
                    }
                }
                int color = (((int) (a / count)) << 24)
                        | (((int) (r / count)) << 16)
                        | (((int) (g / count)) << 8)
                        | ((int) (b / count));
                image.fillRect(x0, y0, x1 - x0, y1 - y0, color);
            }
        }
        return image;
    }
}
