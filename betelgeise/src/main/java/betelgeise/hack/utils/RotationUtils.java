package betelgeise.hack.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;

public class RotationUtils {

    private static final Minecraft mc = Minecraft.getInstance();
    public static float lastyaw = 0.0f;
    public static float lastpitch = 0.0f;
    public static boolean lockedrots = false;

    public static boolean lockedRots() {
        return lockedrots;
    }

    public static float[] getRotationVector(Vec3 vec, boolean randomRotation, float yawRandom, float pitchRandom, float speedRotation) {
        Vec3 eyesPos = mc.player.getEyePosition();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - (mc.player.getY() + mc.player.getEyeHeight() + 0.5);
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        
        float randomYaw = randomRotation ? (float)((Math.random() - 0.5) * 2.0 * yawRandom) : 0.0f;
        float randomPitch = randomRotation ? (float)((Math.random() - 0.5) * 2.0 * pitchRandom) : 0.0f;

        float yaw = (float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0) + randomYaw;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ))) + randomPitch;

        pitch = Mth.clamp(pitch, -90.0f, 90.0f);
        yaw = updateRotation(mc.player.getYRot(), yaw, speedRotation);
        pitch = updateRotation(mc.player.getXRot(), pitch, speedRotation);
        
        return new float[] { yaw, pitch };
    }

    public static float updateRotation(float current, float newValue, float speed) {
        float f = Mth.wrapDegrees(newValue - current);
        if (f > speed) f = speed;
        if (f < -speed) f = -speed;
        return current + f;
    }

    public static float lerpAngle(float delta, float start, float end) {
        start = Mth.wrapDegrees(start);
        end = Mth.wrapDegrees(end);
        float shortestAngle = Mth.wrapDegrees(end - start);
        return start + delta * shortestAngle;
    }

    public static float todeffyaw(float yaw) {
        float yawn = yaw;
        if (yawn < 0.0f) {
            yawn *= -1.0f;
            yawn += 180.0f;
        } else {
            yawn = 180.0f - yaw;
        }
        if (yawn < 0.0f) {
            yawn *= -1.0f;
            yawn %= 360.0f;
            yawn = 360.0f - yawn;
        }
        return yawn % 360.0f;
    }

    public static float tomineyaw(float yaw) {
        yaw = mody(yaw);
        if (yaw < 0.0f) {
            yaw = 360.0f - yaw * -1.0f;
        }
        float yawn = yaw;
        if (yaw <= 180.0f) {
            yawn = 180.0f - yaw;
        } else {
            yawn = yaw - 180.0f;
            yawn *= -1.0f;
        }
        return yawn % 360.0f;
    }

    public static float getRotToPos(double posX, double posZ) {
        float deltaX = (float)(posX - mc.player.getX());
        float deltaZ = (float)(posZ - mc.player.getZ());
        float yaw = (float)Math.toDegrees(-Math.atan(deltaX / deltaZ));
        if (deltaX < 0.0f && deltaZ < 0.0f) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan(deltaZ / deltaX)));
        } else if (deltaX > 0.0f && deltaZ < 0.0f) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan(deltaZ / deltaX)));
        }
        if (yaw < -360.0f) yaw += 360.0f;
        if (yaw > 360.0f) yaw -= 360.0f;
        return yaw;
    }

    public static float getFovToEntity(Entity entity) {
        double diffX = entity.getX() - mc.player.getX();
        double diffZ = entity.getZ() - mc.player.getZ();
        return Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0) - mc.player.getYRot());
    }

    public static float pitchdiff(float pitch1, float pitch2) {
        return Math.abs(pitch1 - pitch2);
    }

    public static float yawdiff(float yaw1, float yaw2) {
        float yaw3 = (float)(Math.abs(yaw1 - yaw2) % 360.0);
        if (yaw3 > 180.0f) {
            yaw3 = 360.0f - yaw3;
        }
        return yaw3;
    }

    public static double yawdiff(double yaw1, double yaw2) {
        float yaw3 = (float)(Math.abs(yaw1 - yaw2) % 360.0);
        if (yaw3 > 180.0f) {
            yaw3 = 360.0f - yaw3;
        }
        return yaw3;
    }

    public static float yawdeffdiff(float yaw1, float yaw2) {
        yaw1 = mody(yaw1);
        if (yaw1 < 0.0f) yaw1 = 360.0f - yaw1 * -1.0f;
        yaw2 = mody(yaw2);
        if (yaw2 < 0.0f) yaw2 = 360.0f - yaw2 * -1.0f;
        float ans1 = Math.abs(yaw1 - yaw2);
        float fyawto360 = Math.min(360.0f - yaw1, yaw1);
        float syawto360 = Math.min(360.0f - yaw2, yaw2);
        return Math.min(ans1, Math.abs(fyawto360 + syawto360));
    }

    public static float addpitch(float pitch1, float pitch2, float value, boolean over) {
        if (pitch1 > pitch2) {
            if (over && pitch1 - value < pitch2) {
                pitch1 = pitch2;
            } else {
                pitch1 -= value;
            }
        } else if (over && pitch1 + value > pitch2) {
            pitch1 = pitch2;
        } else {
            pitch1 += value;
        }
        return pitch1;
    }

    public static float addyaw(float yaw1, float yaw2, float value, boolean over, boolean rotlimitfix) {
        float resultyaw = tomineyaw(adddeffyaw(todeffyaw(yaw1), todeffyaw(yaw2), value, over));
        float lastyawdiff = yawdiff(yaw1, resultyaw);
        if (Math.abs(yawdiff(addyaw(yaw1, lastyawdiff, value, over), resultyaw)) > 0.001) {
            lastyawdiff *= -1.0f;
        }
        if (rotlimitfix) {
            return yaw1 - lastyawdiff;
        }
        return resultyaw;
    }

    public static float addyaw(float yaw1, float yaw2, float value, boolean over) {
        return tomineyaw(adddeffyaw(todeffyaw(yaw1), todeffyaw(yaw2), value, over));
    }

    public static float adddeffyaw(float yaw1, float yaw2, float value, boolean over) {
        yaw1 = mody(yaw1);
        if (yaw1 < 0.0f) yaw1 = 360.0f - yaw1 * -1.0f;
        yaw2 = mody(yaw2);
        if (yaw2 < 0.0f) yaw2 = 360.0f - yaw2 * -1.0f;
        value = mody(value);
        if (over && yawdeffdiff(yaw1, yaw2) <= value) {
            return yaw2;
        }
        if (yaw1 >= yaw2) {
            float ans1 = Math.abs(yaw1 - yaw2);
            float fyawto360 = yaw1 <= 180.0f ? yaw1 : 360.0f - yaw1;
            float syawto360 = yaw2 <= 180.0f ? yaw2 : 360.0f - yaw2;
            float ans2 = Math.abs(fyawto360 + syawto360);
            float ans3;
            if (ans1 <= ans2) {
                ans3 = mody(yaw1 - value);
                if (ans3 < 0.0f) ans3 = 360.0f - ans3 * -1.0f;
                return ans3;
            }
            ans3 = mody(yaw1 + value);
            if (ans3 < 0.0f) ans3 = 360.0f - ans3 * -1.0f;
            return ans3;
        } else {
            float ans1 = Math.abs(yaw1 - yaw2);
            float fyawto360 = yaw1 <= 180.0f ? yaw1 : 360.0f - yaw1;
            float syawto360 = yaw2 <= 180.0f ? yaw2 : 360.0f - yaw2;
            float ans2 = Math.abs(fyawto360 + syawto360);
            float ans3;
            if (ans1 < ans2) {
                ans3 = mody(yaw1 + value);
                if (ans3 < 0.0f) ans3 = 360.0f - ans3 * -1.0f;
                return ans3;
            }
            ans3 = mody(yaw1 - value);
            if (ans3 < 0.0f) {
                ans3 *= -1.0f;
                ans3 = 360.0f - ans3;
            }
            return ans3;
        }
    }

    public static float mody(float yaw) {
        return yaw % 360.0f;
    }

    public static Vec3 getVectorFromRotation(float yaw, float pitch) {
        float f = pitch * 0.017453292F;
        float g = -yaw * 0.017453292F;
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3((double)(i * j), (double)(-k), (double)(h * j));
    }

    public static Vec3 getNearestVec(AABB box, float currentYaw, float currentPitch) {
        List<Vec3> visiblePoints = new ArrayList<>();
        for (double x = box.minX; x <= box.maxX; x += 0.025) {
            for (double y = box.minY; y <= box.maxY; y += 0.025) {
                for (double z = box.minZ; z <= box.maxZ; z += 0.025) {
                    Vec3 temp = new Vec3(x, y, z);
                    visiblePoints.add(temp);
                }
            }
        }
        if (visiblePoints.isEmpty()) {
            return getVectorFromRotation(currentYaw, currentPitch);
        }
        Vec3 lastPoint = visiblePoints.get(0);
        return lastPoint;
    }
}