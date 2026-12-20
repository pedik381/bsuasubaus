package betelgeise.hack.utils;

import java.awt.Color;

import com.mojang.blaze3d.systems.RenderSystem;

public class GradientUtil {

    private static final ShaderUtil gradientMaskShader = new ShaderUtil("gradientMask");
    private static final ShaderUtil gradientShader = new ShaderUtil("gradient");

    public static void drawGradient(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        gradientShader.init();
        gradientShader.setupRect(x, y, width, height);
        gradientShader.setUniformColor("color1", bottomLeft, alpha);
        gradientShader.setUniformColor("color2", topLeft, alpha);
        gradientShader.setUniformColor("color3", bottomRight, alpha);
        gradientShader.setUniformColor("color4", topRight, alpha);

        ShaderUtil.drawQuads(x, y, width, height);

        gradientShader.unload();
        RenderSystem.disableBlend();
    }

    public static void drawGradientLR(float x, float y, float width, float height, float alpha, Color left, Color right) {
        drawGradient(x, y, width, height, alpha, left, left, right, right);
    }

    public static void drawGradientTB(float x, float y, float width, float height, float alpha, Color top, Color bottom) {
        drawGradient(x, y, width, height, alpha, bottom, top, bottom, top);
    }

    public static void applyGradientHorizontal(float x, float y, float width, float height, float alpha, Color left, Color right, Runnable content) {
        applyGradient(x, y, width, height, alpha, left, left, right, right, content);
    }

    public static void applyGradientVertical(float x, float y, float width, float height, float alpha, Color top, Color bottom, Runnable content) {
        applyGradient(x, y, width, height, alpha, bottom, top, bottom, top, content);
    }

    public static void applyGradientCornerRL(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topRight, Runnable content) {
        Color mixedColor = ColorUtil.interpolateColorC(topRight, bottomLeft, .5f);
        applyGradient(x, y, width, height, alpha, bottomLeft, mixedColor, mixedColor, topRight, content);
    }

    public static void applyGradient(float x, float y, float width, float height, float alpha, Color bottomLeft, Color topLeft, Color bottomRight, Color topRight, Runnable content) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        gradientMaskShader.init();
        gradientMaskShader.setupRect(x, y, width, height);
        gradientMaskShader.setUniformf("alpha", alpha);
        gradientMaskShader.setUniformi("tex", 0);
        gradientMaskShader.setUniformColor3("color1", bottomLeft);
        gradientMaskShader.setUniformColor3("color2", topLeft);
        gradientMaskShader.setUniformColor3("color3", bottomRight);
        gradientMaskShader.setUniformColor3("color4", topRight);

        content.run();

        gradientMaskShader.unload();
        RenderSystem.disableBlend();
    }
}