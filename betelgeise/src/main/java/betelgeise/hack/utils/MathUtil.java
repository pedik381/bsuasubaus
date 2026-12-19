package betelgeise.hack.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class MathUtil implements IMinecraft {

    public static boolean isHover(int mouseX, int mouseY, float x, float y, float w, float h) {
        return mouseX > x && mouseX < x + w && mouseY > y && mouseY < y + h;
    }

    public static double fpsTime() {
        int fps = Minecraft.getFps();
        return fps > 0 ? (1.0 / fps) : 1.0;
    }

    public static float lerp(float end, float start, float multiple) {
        return (float) (end + (start - end) * Mth.clamp(fpsTime() * multiple, 0, 1));
    }
}