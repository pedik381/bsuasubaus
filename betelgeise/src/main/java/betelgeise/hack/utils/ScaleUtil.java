package betelgeise.hack.utils;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Vector2f;

public class ScaleUtil implements IMinecraft {
    public static void setScale(float factor) {
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, sr.getWidth() / factor, sr.getHeight() / factor, 0, 1000, 21000), ProjectionType.ORTHOGRAPHIC);
    }

    public static Vector2f getScaled(double x, double y) {
        double scaleFactor = sr.getGuiScale();
        return new Vector2f((float)(x * scaleFactor / 2.f), (float)(y * scaleFactor / 2.f));
    }

    public static void setDefault() {
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, (float)(sr.getWidth() / sr.getGuiScale()), (float)(sr.getHeight() / sr.getGuiScale()), 0, 1000, 21000), ProjectionType.ORTHOGRAPHIC);
    }
}