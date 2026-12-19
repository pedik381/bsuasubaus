package betelgeise.hack.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class a {

    private static final Minecraft mc = Minecraft.getInstance();

    public static double motionX() {
        return mc.player != null ? mc.player.getDeltaMovement().x : 0;
    }

    public static void motionX(double x) {
        if (mc.player != null) {
            Vec3 m = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(x, m.y, m.z);
        }
    }

    public static double motionY() {
        return mc.player != null ? mc.player.getDeltaMovement().y : 0;
    }

    public static void motionY(double y) {
        if (mc.player != null) {
            Vec3 m = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(m.x, y, m.z);
        }
    }

    public static double motionZ() {
        return mc.player != null ? mc.player.getDeltaMovement().z : 0;
    }

    public static void motionZ(double z) {
        if (mc.player != null) {
            Vec3 m = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(m.x, m.y, z);
        }
    }

    public static void setMotion(double x, double y, double z) {
        if (mc.player != null) {
            mc.player.setDeltaMovement(x, y, z);
        }
    }

    public static void stop() {
        if (mc.player != null) {
            mc.player.setDeltaMovement(0, 0, 0);
        }
    }
}