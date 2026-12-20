package betelgeise.hack.utils;

import java.awt.Color;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;

public class RoundedUtil {

    public static ShaderUtil roundedShader = new ShaderUtil("roundedRect");
    public static ShaderUtil roundedOutlineShader = new ShaderUtil("roundRectOutline");
    public static ShaderUtil roundedOutlineGradientShader = new ShaderUtil("roundRectOutlineGradient");
    private static final ShaderUtil roundedTexturedShader = new ShaderUtil("roundRectTexture");
    private static final ShaderUtil roundedGradientShader = new ShaderUtil("roundedRectGradient");

    private static float scale() {
        return (float) Minecraft.getInstance().getWindow().getGuiScale();
    }

    public static void drawRound(float x, float y, float width, float height, float radius, Color color) {
        drawRound(x, y, width, height, radius, false, color);
    }

    public static void drawGradientHorizontal(float x, float y, float width, float height, float radius, Color left, Color right) {
        drawGradientRound(x, y, width, height, radius, left, left, right, right);
    }

    public static void drawGradientVertical(float x, float y, float width, float height, float radius, Color top, Color bottom) {
        drawGradientRound(x, y, width, height, radius, bottom, top, bottom, top);
    }

    public static void drawGradientCornerLR(float x, float y, float width, float height, float radius, Color topLeft, Color bottomRight) {
        Color mixedColor = ColorUtil.interpolateColorC(topLeft, bottomRight, .5f);
        drawGradientRound(x, y, width, height, radius, mixedColor, topLeft, bottomRight, mixedColor);
    }

    public static void drawGradientCornerRL(float x, float y, float width, float height, float radius, Color bottomLeft, Color topRight) {
        Color mixedColor = ColorUtil.interpolateColorC(topRight, bottomLeft, .5f);
        drawGradientRound(x, y, width, height, radius, bottomLeft, mixedColor, mixedColor, topRight);
    }

    public static void drawGradientRound(float x, float y, float width, float height, float radius, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        roundedGradientShader.init();
        setupRoundedRectUniforms(x, y, width, height, radius, roundedGradientShader);
        roundedGradientShader.setUniformColor("color1", bottomLeft);
        roundedGradientShader.setUniformColor("color2", topLeft);
        roundedGradientShader.setUniformColor("color3", bottomRight);
        roundedGradientShader.setUniformColor("color4", topRight);
        ShaderUtil.drawQuads(x - 1, y - 1, width + 2, height + 2);
        roundedGradientShader.unload();
        RenderSystem.disableBlend();
    }

    public static void drawRound(float x, float y, float width, float height, float radius, boolean blur, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        roundedShader.init();

        setupRoundedRectUniforms(x, y, width, height, radius, roundedShader);
        roundedShader.setUniformi("blur", blur ? 1 : 0);
        roundedShader.setUniformColor("color", color);

        ShaderUtil.drawQuads(x - 1, y - 1, width + 2, height + 2);
        roundedShader.unload();
        RenderSystem.disableBlend();
    }

    public static void drawRoundOutline(float x, float y, float width, float height, float radius, float outlineThickness, Color color, Color outlineColor) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        roundedOutlineShader.init();

        setupRoundedRectUniforms(x, y, width, height, radius, roundedOutlineShader);
        roundedOutlineShader.setUniformf("outlineThickness", outlineThickness * scale());
        roundedOutlineShader.setUniformColor("color", color);
        roundedOutlineShader.setUniformColor("outlineColor", outlineColor);

        ShaderUtil.drawQuads(x - (2 + outlineThickness), y - (2 + outlineThickness), width + (4 + outlineThickness * 2), height + (4 + outlineThickness * 2));
        roundedOutlineShader.unload();
        RenderSystem.disableBlend();
    }

    public static void drawRoundTextured(float x, float y, float width, float height, float radius, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        roundedTexturedShader.init();
        roundedTexturedShader.setUniformi("textureIn", 0);
        setupRoundedRectUniforms(x, y, width, height, radius, roundedTexturedShader);
        roundedTexturedShader.setUniformf("alpha", alpha);
        ShaderUtil.drawQuads(x - 1, y - 1, width + 2, height + 2);
        roundedTexturedShader.unload();
        RenderSystem.disableBlend();
    }

    private static void setupRoundedRectUniforms(float x, float y, float width, float height, float radius, ShaderUtil shader) {
        shader.setupRect(x, y, width, height);
        shader.setUniformf("radius", radius * scale());
    }

    public static void drawRoundCircle(float x, float y, float radius, Color color) {
        drawRound(x - radius / 2.0F, y - radius / 2.0F, radius, radius, radius / 2.0F - 0.5F, color);
    }

    public static void drawRoundOutlineGradient(float x, float y, float width, float height, float radius, float thickness, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        roundedOutlineGradientShader.init();
        setupRoundedRectUniforms(x, y, width, height, radius, roundedOutlineGradientShader);
        roundedOutlineGradientShader.setUniformf("outlineThickness", thickness);
        roundedOutlineGradientShader.setUniformf("color", 0f, 0f, 0f, 0f);
        roundedOutlineGradientShader.setUniformColor("outlineColor1", bottomLeft);
        roundedOutlineGradientShader.setUniformColor("outlineColor2", topLeft);
        roundedOutlineGradientShader.setUniformColor("outlineColor3", bottomRight);
        roundedOutlineGradientShader.setUniformColor("outlineColor4", topRight);
        ShaderUtil.drawQuads(x - (2.0f + thickness), y - (2.0f + thickness), width + (4.0f + thickness * 2.0f), height + (4.0f + thickness * 2.0f));
        roundedOutlineGradientShader.unload();
        RenderSystem.disableBlend();
    }
}