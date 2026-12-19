package betelgeise.hack.utils;

import com.jhlabs.image.GaussianFilter;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Objects;

public class GlowUtil implements IMinecraft {
    private static final HashMap<Integer, ResourceLocation> shadowCache = new HashMap<>();
    private static int textureCounter = 0;

    private static ResourceLocation getOrCreateTexture(int identifier, int glowRadius, float width, float height) {
        if (shadowCache.containsKey(identifier)) {
            return shadowCache.get(identifier);
        }
        if (width <= 0.0F) width = 1.0F;
        if (height <= 0.0F) height = 1.0F;
        int w = (int) width;
        int h = (int) height;
        BufferedImage original = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics g = original.getGraphics();
        g.setColor(Color.white);
        g.fillRect(glowRadius, glowRadius, w - glowRadius * 2, h - glowRadius * 2);
        g.dispose();
        GaussianFilter op = new GaussianFilter(glowRadius);
        BufferedImage blurred = op.filter(original, null);
        NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = blurred.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g2 = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                nativeImage.setPixel(x, y, (a << 24) | (b << 16) | (g2 << 8) | r);
            }
        }
        DynamicTexture dynTex = new DynamicTexture(nativeImage);
        ResourceLocation loc = ResourceLocation.fromNamespaceAndPath("hack", "glow/shadow_" + textureCounter++);
        mc.getTextureManager().register(loc, dynTex);
        shadowCache.put(identifier, loc);
        return loc;
    }

    private static void setupRender(GuiGraphics guiGraphics, ResourceLocation loc) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0, mc.getTextureManager().getTexture(loc).getId());
        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
    }

    private static void teardownRender() {
        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawGlow(GuiGraphics guiGraphics, float x, float y, float width, float height, int glowRadius, int color) {
        width += (glowRadius * 2);
        height += (glowRadius * 2);
        x -= glowRadius;
        y -= glowRadius;
        int identifier = String.valueOf((int) width * (int) height + (int) width + (1000000 * glowRadius)).hashCode();
        ResourceLocation loc = getOrCreateTexture(identifier, glowRadius, width, height);
        setupRender(guiGraphics, loc);
        guiGraphics.pose().pushPose();
        Matrix4f m = guiGraphics.pose().last().pose();
        float fx = Math.round(x);
        float fy = Math.round(y);
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        builder.addVertex(m, fx, fy, 0).setUv(0, 0).setColor(color);
        builder.addVertex(m, fx, fy + height, 0).setUv(0, 1).setColor(color);
        builder.addVertex(m, fx + width, fy + height, 0).setUv(1, 1).setColor(color);
        builder.addVertex(m, fx + width, fy, 0).setUv(1, 0).setColor(color);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        guiGraphics.pose().popPose();
        teardownRender();
    }

    public static void drawGlowHorizontal(GuiGraphics guiGraphics, float x, float y, float width, float height, int glowRadius, Color color1, Color color2) {
        width += (glowRadius * 2);
        height += (glowRadius * 2);
        x -= glowRadius;
        y -= glowRadius;
        int identifier = Objects.hash((int) width, (int) height, glowRadius);
        ResourceLocation loc = getOrCreateTexture(identifier, glowRadius, width, height);
        setupRender(guiGraphics, loc);
        guiGraphics.pose().pushPose();
        Matrix4f m = guiGraphics.pose().last().pose();
        float fx = Math.round(x);
        float fy = Math.round(y);
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        builder.addVertex(m, fx, fy, 0).setUv(0, 0).setColor(color1.getRGB());
        builder.addVertex(m, fx, fy + height, 0).setUv(0, 1).setColor(color1.getRGB());
        builder.addVertex(m, fx + width, fy + height, 0).setUv(1, 1).setColor(color2.getRGB());
        builder.addVertex(m, fx + width, fy, 0).setUv(1, 0).setColor(color2.getRGB());
        BufferUploader.drawWithShader(builder.buildOrThrow());
        guiGraphics.pose().popPose();
        teardownRender();
    }

    public static void drawGlowNew(GuiGraphics guiGraphics, float x, float y, float width, float height, int glowRadius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        width += (glowRadius * 2);
        height += (glowRadius * 2);
        x -= glowRadius;
        y -= glowRadius;
        int identifier = Objects.hash((int) width, (int) height, glowRadius);
        ResourceLocation loc = getOrCreateTexture(identifier, glowRadius, width, height);
        setupRender(guiGraphics, loc);
        guiGraphics.pose().pushPose();
        Matrix4f m = guiGraphics.pose().last().pose();
        float fx = Math.round(x);
        float fy = Math.round(y);
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        builder.addVertex(m, fx, fy, 0).setUv(0, 0).setColor(topLeft.getRGB());
        builder.addVertex(m, fx, fy + height, 0).setUv(0, 1).setColor(bottomLeft.getRGB());
        builder.addVertex(m, fx + width, fy + height, 0).setUv(1, 1).setColor(bottomRight.getRGB());
        builder.addVertex(m, fx + width, fy, 0).setUv(1, 0).setColor(topRight.getRGB());
        BufferUploader.drawWithShader(builder.buildOrThrow());
        guiGraphics.pose().popPose();
        teardownRender();
    }

    public static void drawGlowGradient(GuiGraphics guiGraphics, float x, float y, float width, float height, int glowRadius, int color1, int color2, int color3, int color4) {
        width += (glowRadius * 2);
        height += (glowRadius * 2);
        x -= glowRadius;
        y -= glowRadius;
        int identifier = String.valueOf((int) width * (int) height + (int) width + glowRadius).hashCode();
        ResourceLocation loc = getOrCreateTexture(identifier, glowRadius, width, height);
        setupRender(guiGraphics, loc);
        guiGraphics.pose().pushPose();
        Matrix4f m = guiGraphics.pose().last().pose();
        float fx = Math.round(x);
        float fy = Math.round(y);
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        builder.addVertex(m, fx, fy, 0).setUv(0, 0).setColor(color1);
        builder.addVertex(m, fx, fy + height, 0).setUv(0, 1).setColor(color2);
        builder.addVertex(m, fx + width, fy + height, 0).setUv(1, 1).setColor(color4);
        builder.addVertex(m, fx + width, fy, 0).setUv(1, 0).setColor(color3);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        guiGraphics.pose().popPose();
        teardownRender();
    }

    public static void drawGlowGradient2(GuiGraphics guiGraphics, float x, float y, float width, float height, int glowRadius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        drawGlowGradient(guiGraphics, x, y, width, height, glowRadius, topLeft.getRGB(), bottomLeft.getRGB(), topRight.getRGB(), bottomRight.getRGB());
    }

    public static void resetColor() {}
}