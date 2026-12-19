package betelgeise.hack.module.modules;

import betelgeise.hack.module.Module;
import betelgeise.hack.module.Category;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.event.EventMotion;
import com.google.common.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.entity.player.Input;
import java.util.concurrent.ThreadLocalRandom;

public class Scaffold extends Module {

    public ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "Snap", "Telly", "UPDATED-NCP");
    public ModeSetting sprintMode = new ModeSetting("Sprint Mode", "Disabled", "Disabled", "Legit");
    public ModeSetting sameY = new ModeSetting("Same Y", "Off", "Off", "On", "Auto Jump");
    public NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 5.0, 10.0, 1.0, 0.5);
    public NumberSetting placeDelay = new NumberSetting("Place Delay", 0.0, 5.0, 0.0, 1.0);
    public NumberSetting minCPS = new NumberSetting("Min CPS", 8.0, 20.0, 1.0, 1.0);
    public NumberSetting maxCPS = new NumberSetting("Max CPS", 12.0, 20.0, 1.0, 1.0);
    public BooleanSetting safeWalk = new BooleanSetting("Safe Walk", true);
    public BooleanSetting airDelay = new BooleanSetting("Air Delay", false);
    public BooleanSetting raycast = new BooleanSetting("Raycast Verify", true);

    private BlockPos targetBlock;
    private Direction enumFacing;
    private BlockPos blockFace;
    private float targetYaw, targetPitch;
    private float serverYaw, serverPitch;
    private int ticksOnAir;
    private double startY;
    private long lastPlaceTime;
    private long currentDelay;
    private boolean wasInAir;
    private long landTime;
    
    private double randomDiffX, randomDiffY, randomDiffZ;
    private double jitterAngle = 0.0;

    public Scaffold() {
        super("Scaffold", Category.MOVE);
        addSettings(mode, sprintMode, sameY, rotationSpeed, placeDelay, minCPS, maxCPS, safeWalk, airDelay, raycast);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player == null) return;
        serverYaw = mc.player.getYRot();
        serverPitch = mc.player.getXRot();
        targetYaw = mc.player.getYRot() - 180;
        targetPitch = 81;
        startY = Math.floor(mc.player.getY());
        targetBlock = null;
        enumFacing = null;
        blockFace = null;
        ticksOnAir = 0;
        lastPlaceTime = System.currentTimeMillis();
        wasInAir = false;
        landTime = 0;
        jitterAngle = 0.0;
        resetClickOffsets();
        generateNextDelay();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.options != null) {
            if (mc.options.keyJump != null) mc.options.keyJump.setDown(false);
            if (mc.options.keySprint != null) mc.options.keySprint.setDown(false);
            if (mc.options.keyUp != null) mc.options.keyUp.setDown(false);
        }
    }

    private void resetClickOffsets() {
        randomDiffX = ThreadLocalRandom.current().nextDouble(0.3, 0.7);
        randomDiffY = ThreadLocalRandom.current().nextDouble(0.3, 0.7);
        randomDiffZ = ThreadLocalRandom.current().nextDouble(0.3, 0.7);
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.level == null) return;

        if (event.isPre()) {
            BlockPos underPlayer = BlockPos.containing(mc.player.getX(), mc.player.getY() - 1.0, mc.player.getZ());
            if (mc.level.getBlockState(underPlayer).getBlock() instanceof AirBlock) {
                ticksOnAir++;
            } else {
                ticksOnAir = 0;
            }

            targetBlock = underPlayer;
            enumFacing = getSmartPlaceDirection(targetBlock);
            if (enumFacing == null) {
                targetBlock = targetBlock.below();
                enumFacing = getSmartPlaceDirection(targetBlock);
            }

            if (enumFacing != null) {
                blockFace = targetBlock.relative(enumFacing);
            }
            calculateRotations();
            
            event.setYaw(serverYaw);
            event.setPitch(serverPitch);

            String currentMode = mode.getMode();
            boolean isTellyOrNcp = currentMode.equalsIgnoreCase("Telly") || currentMode.equalsIgnoreCase("UPDATED-NCP");
            boolean blockMovement = false;

            if (airDelay.isEnabled() && isTellyOrNcp) {
                if (!mc.player.onGround()) {
                    wasInAir = true;
                    blockMovement = true;
                } else {
                    if (wasInAir) {
                        wasInAir = false;
                        landTime = System.currentTimeMillis();
                    }
                    if (System.currentTimeMillis() - landTime < 6) {
                        blockMovement = true;
                    } else {
                        if (mc.options.keyUp.isDown()) {
                            mc.options.keyUp.setDown(true);
                        }
                    }
                }
            }

            if (blockMovement) {
                mc.options.keyUp.setDown(false);
                mc.options.keyLeft.setDown(false);
                mc.options.keyRight.setDown(false);
                mc.options.keyJump.setDown(false);

                if (mc.player.input != null) {
                    mc.player.input.forwardImpulse = 0.0f;
                    mc.player.input.leftImpulse = 0.0f;
                    
                    mc.player.input.keyPresses = new Input(
                        false, 
                        false, 
                        false, 
                        false, 
                        false, 
                        mc.player.input.keyPresses.shift(), 
                        false
                    );
                }
            }
            
            float forward = mc.player.input.forwardImpulse;
            float strafe = mc.player.input.leftImpulse;

            if (forward != 0.0f || strafe != 0.0f) {
                float clientMovementYaw = getDirection(mc.player.getYRot(), forward, strafe);
                float diff = Math.abs(Mth.wrapDegrees(clientMovementYaw - serverYaw));
                
                if (!currentMode.equalsIgnoreCase("UPDATED-NCP") && sprintMode.getMode().equalsIgnoreCase("Legit")) {
                    if (diff > 48.0f) {
                        mc.options.keySprint.setDown(false);
                    } else {
                        mc.options.keySprint.setDown(true);
                    }
                } else if (!currentMode.equalsIgnoreCase("UPDATED-NCP") && sprintMode.getMode().equalsIgnoreCase("Disabled")) {
                    mc.options.keySprint.setDown(false);
                    mc.player.setSprinting(false);
                }
                
                if (currentMode.equalsIgnoreCase("UPDATED-NCP")) {
                    mc.player.setSprinting(true);
                }

                float angleDiff = mc.player.getYRot() - serverYaw;
                double cos = Math.cos(Math.toRadians(angleDiff));
                double sin = Math.sin(Math.toRadians(angleDiff));

                float correctedForward = (float) (forward * cos - strafe * sin);
                float correctedStrafe = (float) (strafe * cos + forward * sin);

                mc.player.input.forwardImpulse = Mth.clamp(correctedForward, -1.0f, 1.0f);
                mc.player.input.leftImpulse = Mth.clamp(correctedStrafe, -1.0f, 1.0f);
            } else {
                if (sprintMode.getMode().equalsIgnoreCase("Legit") || sprintMode.getMode().equalsIgnoreCase("Disabled")) {
                    mc.options.keySprint.setDown(false);
                    mc.player.setSprinting(false);
                }
                if (!blockMovement) {
                    mc.player.input.forwardImpulse = 0.0f;
                    mc.player.input.leftImpulse = 0.0f;
                }
            }

            boolean shouldJump = currentMode.equalsIgnoreCase("Telly") || currentMode.equalsIgnoreCase("UPDATED-NCP") || sameY.getMode().equalsIgnoreCase("Auto Jump");
            if (shouldJump && !blockMovement) {
                if (mc.player.onGround() && (mc.player.input.forwardImpulse != 0 || mc.player.input.leftImpulse != 0)) {
                    mc.options.keyJump.setDown(true);
                } else {
                    mc.options.keyJump.setDown(false);
                }
            }

            if (mc.player.onGround()) {
                startY = Math.floor(mc.player.getY());
            }
        } 
        
        if (event.isPost()) {
            int slot = findBlockSlot();
            if (slot == -1) return;
            mc.player.getInventory().selected = slot;

            if (enumFacing != null && blockFace != null) {
                if (mode.getMode().equalsIgnoreCase("UPDATED-NCP") && mc.player.onGround()) {
                    return;
                }

                if (mode.getMode().equalsIgnoreCase("Telly")) {
                    if (mc.player.onGround() || mc.player.getDeltaMovement().y < - 0.08) {
                        return;
                    }
                }

                if (sameY.getMode().equalsIgnoreCase("On") || sameY.getMode().equalsIgnoreCase("Auto Jump")) {
                    if (startY - 1.0 != Math.floor(targetBlock.getY())) {
                        return;
                    }
                }

                long timePassed = System.currentTimeMillis() - lastPlaceTime;
                if (ticksOnAir >= placeDelay.getValue() && timePassed >= currentDelay) {
                    
                    double diffY = mc.player.getY() - (blockFace.getY() + 1);
                    if (diffY < 0.0625 && !mc.player.onGround()) {
                        return;
                    }

                    Vec3 hitVec = new Vec3(
                        blockFace.getX() + randomDiffX + enumFacing.getStepX() * 0.4,
                        blockFace.getY() + randomDiffY + enumFacing.getStepY() * 0.4,
                        blockFace.getZ() + randomDiffZ + enumFacing.getStepZ() * 0.4
                    );

                    if (raycast.isEnabled()) {
                        Vec3 eyePosition = mc.player.getEyePosition(1.0f);
                        Vec3 lookVector = calculateLookVector(serverYaw, serverPitch);
                        Vec3 rayTraceEnd = eyePosition.add(lookVector.x * 5.0, lookVector.y * 5.0, lookVector.z * 5.0);
                        
                        BlockHitResult ray = mc.level.clip(new net.minecraft.world.level.ClipContext(
                            eyePosition, rayTraceEnd, 
                            net.minecraft.world.level.ClipContext.Block.OUTLINE, 
                            net.minecraft.world.level.ClipContext.Fluid.NONE, 
                            mc.player
                        ));
                        
                        if (ray.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !ray.getBlockPos().equals(blockFace)) {
                            return; 
                        }
                    }

                    BlockHitResult hitResult = new BlockHitResult(hitVec, enumFacing.getOpposite(), blockFace, false);
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hitResult);
                    mc.player.swing(InteractionHand.MAIN_HAND);
                    
                    ticksOnAir = 0;
                    lastPlaceTime = System.currentTimeMillis();
                    resetClickOffsets();
                    generateNextDelay();
                }
            }
        }
    }

    private void generateNextDelay() {
        double min = minCPS.getValue();
        double max = maxCPS.getValue();
        if (min > max) {
            double temp = min;
            min = max;
            max = temp;
        }
        
        double jitter = ThreadLocalRandom.current().nextDouble(-0.4, 0.4);
        double cps = ThreadLocalRandom.current().nextDouble(min, max + 0.1) + jitter;
        cps = Mth.clamp(cps, 1.0, 20.0);
        
        currentDelay = (long) (1000.0 / cps);
    }

    private void calculateRotations() {
        float speedFactor = (float) (rotationSpeed.getValue() / 10.0);
        String currentMode = mode.getMode();

        if (currentMode.equalsIgnoreCase("UPDATED-NCP")) {
            targetYaw = mc.player.getYRot() - 180;
            targetPitch = 83.1f; 
        } 
        else if (blockFace != null && enumFacing != null) {
            Vec3 hitVec = new Vec3(
                blockFace.getX() + randomDiffX + enumFacing.getStepX() * 0.5,
                blockFace.getY() + randomDiffY + enumFacing.getStepY() * 0.5,
                blockFace.getZ() + randomDiffZ + enumFacing.getStepZ() * 0.5
            );

            double diffX = hitVec.x - mc.player.getX();
            double diffY = hitVec.y - (mc.player.getY() + mc.player.getEyeHeight());
            double diffZ = hitVec.z - mc.player.getZ();
            double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

            targetYaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
            targetPitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));
        } 
        else {
            if (currentMode.equalsIgnoreCase("Normal")) {
                targetYaw = mc.player.getYRot() - 180.0f;
                targetPitch = 82.0f;
            } else if (currentMode.equalsIgnoreCase("Snap")) {
                float forward = mc.player.input.forwardImpulse;
                float strafe = mc.player.input.leftImpulse;
                if (forward == 0 && strafe == 0) {
                    targetYaw = mc.player.getYRot() - 180.0f;
                } else {
                    targetYaw = (float) Math.toDegrees(Math.atan2(-strafe, forward)) + mc.player.getYRot() - 180.0f;
                }
                targetPitch = 80.0f;
            } else if (currentMode.equalsIgnoreCase("Telly")) {
                if (mc.player.fallFlyTicks >= 3 || !mc.player.onGround()) {
                    targetYaw = (float) Math.toDegrees(Math.atan2(-mc.player.input.leftImpulse, mc.player.input.forwardImpulse)) + mc.player.getYRot() - 180.2f;
                    targetPitch = 83.2f;
                } else {
                    targetYaw = mc.player.getYRot();
                    targetPitch = mc.player.getXRot();
                }
            }
        }

        jitterAngle += ThreadLocalRandom.current().nextDouble(0.15, 0.45);
        float yawJitter = (float) (Math.sin(jitterAngle) * 0.22);
        float pitchJitter = (float) (Math.cos(jitterAngle) * 0.12);

        targetYaw += yawJitter;
        targetPitch = Mth.clamp(targetPitch + pitchJitter, -90.0f, 90.0f);

        float[] rots = calculateHardwareRotations(serverYaw, serverPitch, targetYaw, targetPitch, speedFactor);
        serverYaw = rots[0];
        serverPitch = rots[1];
    }

    private float[] calculateHardwareRotations(float currentYaw, float currentPitch, float tYaw, float tPitch, float speed) {
        double sensitivity = mc.options.sensitivity().get();
        if (sensitivity <= 0.0) sensitivity = 0.001;
        float f = (float) (sensitivity * 0.6F + 0.2F);
        float f1 = f * f * f * 8.0F;
        float f2 = f1 * 0.15F;

        float yawDiff = Mth.wrapDegrees(tYaw - currentYaw);
        float pitchDiff = tPitch - currentPitch;

        float stepYaw = yawDiff * speed * (Math.abs(yawDiff) < 15.0f ? 0.55f : 1.0f);
        float stepPitch = pitchDiff * speed * (Math.abs(pitchDiff) < 10.0f ? 0.55f : 1.0f);

        int mouseX = Math.round(stepYaw / f2);
        int mouseY = Math.round(stepPitch / f2);

        float finalYaw = currentYaw + (float) mouseX * f2;
        float finalPitch = currentPitch + (float) mouseY * f2;

        return new float[]{Mth.wrapDegrees(finalYaw), Mth.clamp(finalPitch, -90.0f, 90.0f)};
    }

    private Direction getSmartPlaceDirection(BlockPos pos) {
        Direction bestDirection = null;
        double bestDiff = Double.MAX_VALUE;
        Vec3 eyePos = mc.player.getEyePosition(1.0f);

        for (Direction facing : Direction.values()) {
            BlockPos side = pos.relative(facing);
            if (mc.level.getBlockState(side).getBlock() instanceof AirBlock) continue;

            Vec3 faceCenter = new Vec3(
                pos.getX() + 0.5 + facing.getStepX() * 0.5,
                pos.getY() + 0.5 + facing.getStepY() * 0.5,
                pos.getZ() + 0.5 + facing.getStepZ() * 0.5
            );

            double dist = eyePos.distanceTo(faceCenter);
            if (dist > 4.25) continue;

            Vec3 dirToFace = faceCenter.subtract(eyePos).normalize();
            Vec3 lookVec = calculateLookVector(serverYaw, serverPitch);
            double angleDiff = Math.acos(Mth.clamp(lookVec.dot(dirToFace), -1.0, 1.0));

            if (angleDiff < bestDiff) {
                bestDiff = angleDiff;
                bestDirection = facing;
            }
        }
        return bestDirection;
    }

    private Vec3 calculateLookVector(float yaw, float pitch) {
        float f = pitch * ((float)Math.PI / 180F);
        float f1 = -yaw * ((float)Math.PI / 180F);
        float f2 = Mth.cos(f1);
        float f3 = Mth.sin(f1);
        float f4 = Mth.cos(f);
        float f5 = Mth.sin(f);
        return new Vec3(f3 * f4, -f5, f2 * f4);
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                return i;
            }
        }
        return -1;
    }

    private float getDirection(float yaw, float forward, float strafe) {
        if (forward == 0.0F && strafe == 0.0F) return yaw;
        boolean reversed = forward < 0.0F;
        float angle = 0.0F;
        if (strafe > 0.0F) angle = reversed ? -45.0F : 45.0F;
        else if (strafe < 0.0F) angle = reversed ? 45.0F : -45.0F;
        if (reversed) yaw += 180.0F;
        return Mth.wrapDegrees(yaw + angle);
    }
}