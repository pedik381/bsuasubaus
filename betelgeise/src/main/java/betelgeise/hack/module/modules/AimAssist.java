package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.BooleanSetting;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.Random;

public final class AimAssist extends Module {

    private final BooleanSetting requireMouseDown = new BooleanSetting("Require Mouse Down", true);
    private final BooleanSetting breakCheck = new BooleanSetting("Break Check", true);
    private final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    private final BooleanSetting ignoreNaked = new BooleanSetting("Ignore Naked", false);
    private final BooleanSetting prediction = new BooleanSetting("Prediction", true);
    private final BooleanSetting distanceScaling = new BooleanSetting("Distance Scaling", true);

    private final Random random = new Random();
    private Entity target;
    private Vec3 lastTargetPos;

    public AimAssist() {
        super("AimAssist", Category.FIGHT);
        addSettings(requireMouseDown, breakCheck, targetPlayers, ignoreNaked, prediction, distanceScaling);
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;

        if (requireMouseDown.isEnabled() && !mc.options.keyAttack.isDown()) {
            target = null;
            return;
        }

        if (breakCheck.isEnabled() && mc.gameMode.isDestroying()) {
            target = null;
            return;
        }

        target = findTarget();
        if (target == null) return;

        Vec3 targetPos = getAimPosition(target);
        if (targetPos == null) return;

        if (prediction.isEnabled() && lastTargetPos != null && target instanceof LivingEntity) {
            Vec3 velocity = targetPos.subtract(lastTargetPos);
            targetPos = targetPos.add(velocity.scale(2.0));
        }
        lastTargetPos = getAimPosition(target);

        double[] angles = calculateAngles(targetPos);
        float targetYaw = (float) angles[0];
        float targetPitch = (float) angles[1];

        float angleDiff = getAngleDifference(mc.player.getYRot(), targetYaw);
        if (Math.abs(angleDiff) > 45.0) {
            target = null;
            return;
        }

        applySmoothAim(targetYaw, targetPitch);
    }

    private Entity findTarget() {
        Entity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (mc.player.distanceTo(entity) > 4.5) continue;

            if (entity instanceof Player player) {
                if (!targetPlayers.isEnabled()) continue;
                if (ignoreNaked.isEnabled() && !hasArmor(player)) continue;
            } else if (!(entity instanceof Monster) && !(entity instanceof Animal)) {
                continue;
            }

            Vec3 targetPos = getAimPosition(entity);
            if (targetPos == null) continue;

            double[] angles = calculateAngles(targetPos);
            float angleDiff = Math.abs(getAngleDifference(mc.player.getYRot(), (float) angles[0]));
            if (angleDiff > 45.0) continue;

            double score = angleDiff;

            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }

        return best;
    }

    private Vec3 getAimPosition(Entity entity) {
        if (entity == null) return null;
        return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
    }

    private double[] calculateAngles(Vec3 target) {
        Vec3 eyePos = mc.player.getEyePosition();
        double dx = target.x - eyePos.x;
        double dy = target.y - eyePos.y;
        double dz = target.z - eyePos.z;
        double dist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        return new double[]{yaw, pitch};
    }

    private float getAngleDifference(float current, float target) {
        float diff = target - current;
        while (diff > 180) diff -= 360;
        while (diff < -180) diff += 360;
        return diff;
    }

    private void applySmoothAim(float targetYaw, float targetPitch) {
        float yawDiff = getAngleDifference(mc.player.getYRot(), targetYaw);
        float pitchDiff = targetPitch - mc.player.getXRot();

        double speedFactor = 0.5;

        if (distanceScaling.isEnabled()) {
            double angleDist = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
            speedFactor *= Math.min(1.0, angleDist / 30.0 + 0.3);
        }

        float randYaw = (float) ((random.nextDouble() - 0.5) * 0.5);
        float randPitch = (float) ((random.nextDouble() - 0.5) * 0.5);

        float newYaw = mc.player.getYRot() + (float) (yawDiff * speedFactor) + randYaw;
        float newPitch = mc.player.getXRot() + (float) (pitchDiff * speedFactor) + randPitch;

        mc.player.setYRot(newYaw);
        mc.player.setXRot(Mth.clamp(newPitch, -90, 90));
    }

    private boolean hasArmor(Player player) {
        return !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() ||
               !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ||
               !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() ||
               !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    @Override
    public void onDisable() {
        target = null;
        lastTargetPos = null;
        super.onDisable();
    }
}