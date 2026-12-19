package betelgeise.hack.utils;

import org.joml.Vector3d;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class MovementUtils {
    protected static Minecraft mc = Minecraft.getInstance();

    public static boolean isMoving() {
        return mc.player.input.forwardImpulse != 0 || mc.player.input.leftImpulse != 0;
    }

    public static double getSpeed() {
        double x = mc.player.getDeltaMovement().x;
        double z = mc.player.getDeltaMovement().z;
        return Math.sqrt(x * x + z * z);
    }

    public static void setSpeed(double speed) {
        double forward = mc.player.input.forwardImpulse;
        double strafe = mc.player.input.leftImpulse;
        float yaw = mc.player.getYRot();

        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setDeltaMovement(0, mc.player.getDeltaMovement().y, 0);
        } else {

            if (forward != 0.0) {
                if (strafe > 0.0) {
                    yaw += (float)(forward > 0.0 ? -45 : 45);
                } else if (strafe < 0.0) {
                    yaw += (float)(forward > 0.0 ? 45 : -45);
                }
                strafe = 0.0;
                if (forward > 0.0) {
                    forward = 1.0;
                } else if (forward < 0.0) {
                    forward = -1.0;
                }
            } else if (strafe != 0.0) {
                yaw += (float)(strafe > 0.0 ? -90 : 90);
                strafe = 0.0;
                forward = 1.0;
            }
            double radYaw = Math.toRadians(yaw);
            double motionX = -Math.sin(radYaw) * speed * forward;
            double motionZ = Math.cos(radYaw) * speed * forward;

            mc.player.setDeltaMovement(motionX, mc.player.getDeltaMovement().y, motionZ);
        }
    }
    
    private static void multiplySpeed(double multiplier) {
        if (mc.player == null) return;
        Vec3 m = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(m.x * multiplier, m.y, m.z * multiplier);
    }

    public static void setSpeed2(double speed) {
        if (!isMoving()) {
            mc.player.setDeltaMovement(0, mc.player.getDeltaMovement().y, 0);
            return;
        }

        double forward = mc.player.input.forwardImpulse;
        double strafe = mc.player.input.leftImpulse;
        float yaw = mc.player.getYRot();

        if (forward != 0.0) {
            if (strafe > 0.0) {
                yaw += (float)(forward > 0.0 ? -45 : 45);
            } else if (strafe < 0.0) {
                yaw += (float)(forward > 0.0 ? 45 : -45);
            }
            if (forward < 0.0) {
                yaw += 180;
            }
        } else if (strafe != 0.0) {
            yaw += (float)(strafe > 0.0 ? -90 : 90);
        }

        double radYaw = Math.toRadians(yaw);

        while (getSpeed() > speed) {
            multiplySpeed(0.999);
        }

        double currentSpeed = getSpeed();
        
        double motionX = -Math.sin(radYaw) * currentSpeed;
        double motionZ = Math.cos(radYaw) * currentSpeed;

        mc.player.setDeltaMovement(motionX, mc.player.getDeltaMovement().y, motionZ);
    }
}
