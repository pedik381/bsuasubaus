package betelgeise.hack.utils;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import betelgeise.hack.utils.font.api.msdf.MsdfFont;

import java.awt.Color;
import java.util.function.Supplier;

public class RenderUtil implements IMinecraft {

    public static void drawRect(GuiGraphics guiGraphics, float x, float y, float width, float height, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        shader.getUniform("Size").set(width, height);
        shader.getUniform("Radius").set(0.f, 0.f, 0.f, 0.f);
        shader.getUniform("Smoothness").set(0.f);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        builder.addVertex(matrix4f, x, y, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y, 0).setColor(color.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawRoundedRect(GuiGraphics guiGraphics, float x, float y, float width, float height, float radius, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        shader.getUniform("Size").set(width, height);
        shader.getUniform("Radius").set(radius, radius, radius, radius);
        shader.getUniform("Smoothness").set(1.f);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        builder.addVertex(matrix4f, x, y, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y, 0).setColor(color.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawBlurredShadow(GuiGraphics guiGraphics, float x, float y, float width, float height, float radius, float blurRadius, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        float expandedX = x - blurRadius;
        float expandedY = y - blurRadius;
        float expandedWidth = width + blurRadius * 2;
        float expandedHeight = height + blurRadius * 2;

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        if (shader.getUniform("Size") != null) shader.getUniform("Size").set(expandedWidth, expandedHeight);
        if (shader.getUniform("Radius") != null) shader.getUniform("Radius").set(radius + blurRadius, radius + blurRadius, radius + blurRadius, radius + blurRadius);
        if (shader.getUniform("Smoothness") != null) shader.getUniform("Smoothness").set(blurRadius);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        builder.addVertex(matrix4f, expandedX, expandedY, 0).setColor(r, g, b, a);
        builder.addVertex(matrix4f, expandedX, expandedY + expandedHeight, 0).setColor(r, g, b, a);
        builder.addVertex(matrix4f, expandedX + expandedWidth, expandedY + expandedHeight, 0).setColor(r, g, b, a);
        builder.addVertex(matrix4f, expandedX + expandedWidth, expandedY, 0).setColor(r, g, b, a);

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
    public static void drawBlurredShadowGradient(GuiGraphics guiGraphics, float x, float y, float width, float height, float radius, float blurRadius, Color topLeft, Color bottomLeft, Color bottomRight, Color topRight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        float expandedX = x - blurRadius;
        float expandedY = y - blurRadius;
        float expandedWidth = width + blurRadius * 2;
        float expandedHeight = height + blurRadius * 2;

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        if (shader.getUniform("Size") != null) shader.getUniform("Size").set(expandedWidth, expandedHeight);
        if (shader.getUniform("Radius") != null) shader.getUniform("Radius").set(radius + blurRadius, radius + blurRadius, radius + blurRadius, radius + blurRadius);
        if (shader.getUniform("Smoothness") != null) shader.getUniform("Smoothness").set(blurRadius);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        builder.addVertex(matrix4f, expandedX,                 expandedY,                  0).setColor(topLeft.getRed(),     topLeft.getGreen(),     topLeft.getBlue(),     topLeft.getAlpha());
        builder.addVertex(matrix4f, expandedX,                 expandedY + expandedHeight, 0).setColor(bottomLeft.getRed(),  bottomLeft.getGreen(),  bottomLeft.getBlue(),  bottomLeft.getAlpha());
        builder.addVertex(matrix4f, expandedX + expandedWidth, expandedY + expandedHeight, 0).setColor(bottomRight.getRed(), bottomRight.getGreen(), bottomRight.getBlue(), bottomRight.getAlpha());
        builder.addVertex(matrix4f, expandedX + expandedWidth, expandedY,                  0).setColor(topRight.getRed(),    topRight.getGreen(),    topRight.getBlue(),    topRight.getAlpha());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawRoundedGradientRect(GuiGraphics guiGraphics, float x, float y, float width, float height, float radius, Color c1, Color c2, Color c3, Color c4) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        if (shader.getUniform("Size") != null) shader.getUniform("Size").set(width, height);
        if (shader.getUniform("Radius") != null) shader.getUniform("Radius").set(radius, radius, radius, radius);
        if (shader.getUniform("Smoothness") != null) shader.getUniform("Smoothness").set(1.0f);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        builder.addVertex(matrix4f, x, y, 0).setColor(c1.getRGB());
        builder.addVertex(matrix4f, x, y + height, 0).setColor(c2.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setColor(c3.getRGB());
        builder.addVertex(matrix4f, x + width, y, 0).setColor(c4.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawRoundedRect(GuiGraphics guiGraphics, float x, float y, float width, float height, Vector4f radius, Color color, float smoothness) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Matrix4f matrix4f = guiGraphics.pose.last().pose();
        CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_RECTANGLE);

        shader.getUniform("Size").set(width, height);
        shader.getUniform("Radius").set(radius.x(), radius.y(), radius.z(), radius.w());
        shader.getUniform("Smoothness").set(smoothness);

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        builder.addVertex(matrix4f, x, y, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y, 0).setColor(color.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static class Blur implements IMinecraft {
        private static final Supplier<RenderTarget> TEMP_FBO_SUPPLIER = Suppliers
                .memoize(() -> new MainTarget(1920, 1024, false));

        public static void drawBlur(GuiGraphics guiGraphics, float x, float y, float width, float height, float radius, float blurRadius, Color color) {
            RenderTarget MAIN_FBO = mc.getMainRenderTarget();
            RenderTarget fbo = TEMP_FBO_SUPPLIER.get();

            if (fbo.width != MAIN_FBO.width || fbo.height != MAIN_FBO.height) {
                fbo.resize(MAIN_FBO.width, MAIN_FBO.height);
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            fbo.bindWrite(false);
            MAIN_FBO.blitToScreen(fbo.width, fbo.height);
            MAIN_FBO.bindWrite(false);

            RenderSystem.setShaderTexture(0, fbo.getColorTextureId());

            Matrix4f matrix4f = guiGraphics.pose.last().pose();
            CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_BLUR);

            shader.getUniform("Size").set(width, height);
            shader.getUniform("Radius").set(radius, radius, radius, radius);
            shader.getUniform("Smoothness").set(1.f);
            shader.getUniform("BlurRadius").set(blurRadius);

            BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            builder.addVertex(matrix4f, x, y, 0).setColor(color.getRGB());
            builder.addVertex(matrix4f, x, y + height, 0).setColor(color.getRGB());
            builder.addVertex(matrix4f, x + width, y + height, 0).setColor(color.getRGB());
            builder.addVertex(matrix4f, x + width, y, 0).setColor(color.getRGB());

            BufferUploader.drawWithShader(builder.buildOrThrow());
            RenderSystem.setShaderTexture(0, 0);

            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    public static class Font implements IMinecraft {
        public static void drawString(GuiGraphics guiGraphics, MsdfFont font, float size, float spacing, String text, float x, float y, int color) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            RenderSystem.setShaderTexture(0, font.getTextureId());
            CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_MSDF);

            shader.getUniform("Range").set(font.getAtlas().range());
            shader.getUniform("Thickness").set(0.05f);
            shader.getUniform("Smoothness").set(0.5f);
            shader.getUniform("Outline").set(0);

            BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            Matrix4f matrix4f = guiGraphics.pose.last().pose();

            font.applyGlyphs(matrix4f, builder, text, size, 0.05f * 0.5f * size, spacing, x, y + font.getMetrics().baselineHeight() * size, 0, color);

            BufferUploader.drawWithShader(builder.buildOrThrow());
            RenderSystem.setShaderTexture(0, 0);

            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }

        public static void drawStringWithDefaultRender(GuiGraphics guiGraphics, MsdfFont font, float size, float spacing, String text, float x, float y, int color) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            RenderSystem.setShaderTexture(0, font.getTextureId());
            CompiledShaderProgram shader = RenderSystem.setShader(CoreShaders.RENDERTYPE_MSDF);

            shader.getUniform("Range").set(font.getAtlas().range());
            shader.getUniform("Thickness").set(0.05f);
            shader.getUniform("Smoothness").set(0.5f);
            shader.getUniform("Outline").set(0);

            VertexConsumer builder = guiGraphics.getBufferSource().getBuffer(RenderType.msdf());
            Matrix4f matrix4f = guiGraphics.pose.last().pose();

            font.applyGlyphs(matrix4f, builder, text, size, 0.05f * 0.5f * size, spacing, x, y + font.getMetrics().baselineHeight() * size, 0, color);
            RenderSystem.setShaderTexture(0, 0);

            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
    public static void drawImage(GuiGraphics guiGraphics, ResourceLocation texture, float x, float y, float width, float height) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
        Matrix4f matrix4f = guiGraphics.pose.last().pose();

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        builder.addVertex(matrix4f, x,         y,          0).setUv(0f, 0f).setColor(0xFFFFFFFF);
        builder.addVertex(matrix4f, x,         y + height, 0).setUv(0f, 1f).setColor(0xFFFFFFFF);
        builder.addVertex(matrix4f, x + width, y + height, 0).setUv(1f, 1f).setColor(0xFFFFFFFF);
        builder.addVertex(matrix4f, x + width, y,          0).setUv(1f, 0f).setColor(0xFFFFFFFF);

        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.setShaderTexture(0, 0);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawImage(GuiGraphics guiGraphics, ResourceLocation texture, float x, float y, float width, float height, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        RenderSystem.setShaderTexture(0, texture);

        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);

        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);

        Matrix4f matrix4f = guiGraphics.pose.last().pose();

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        builder.addVertex(matrix4f, x, y, 0).setUv(0f, 0f).setColor(color.getRGB());
        builder.addVertex(matrix4f, x, y + height, 0).setUv(0f, 1f).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setUv(1f, 1f).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y, 0).setUv(1f, 0f).setColor(color.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());

        RenderSystem.setShaderTexture(0, 0);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawImage(GuiGraphics guiGraphics, ResourceLocation texture,
                                  float x, float y, float width, float height,
                                  float u0, float v0, float u1, float v1, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);        Matrix4f matrix4f = guiGraphics.pose.last().pose();

        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        builder.addVertex(matrix4f, x,         y,          0).setUv(u0, v0).setColor(color.getRGB());
        builder.addVertex(matrix4f, x,         y + height, 0).setUv(u0, v1).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y + height, 0).setUv(u1, v1).setColor(color.getRGB());
        builder.addVertex(matrix4f, x + width, y,          0).setUv(u1, v0).setColor(color.getRGB());

        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.setShaderTexture(0, 0);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
    public static void dh(GuiGraphics guiGraphics, AbstractClientPlayer playerTarget, float x, float y, float width, float height, float radius, Color color) {
        StencilUtil.initStencilToWrite();
        
        drawRoundedRect(guiGraphics, x, y, width, height, radius, Color.WHITE);
        
        StencilUtil.readStencilBuffer(1);
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, playerTarget.getSkin().texture());
        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);

        Matrix4f matrix4f = guiGraphics.pose().last().pose();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        float u1 = 8.0F / 64.0F;
        float v1 = 8.0F / 64.0F;
        float u2 = 16.0F / 64.0F;
        float v2 = 16.0F / 64.0F;

        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        builder.addVertex(matrix4f, x, y + height, 0).setUv(u1, v2).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x + width, y + height, 0).setUv(u2, v2).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x + width, y, 0).setUv(u2, v1).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x, y, 0).setUv(u1, v1).setColor(r, g, b, a);

        BufferUploader.drawWithShader(builder.buildOrThrow());
        
        RenderSystem.disableBlend();
        StencilUtil.uninitStencilBuffer();
    }
}