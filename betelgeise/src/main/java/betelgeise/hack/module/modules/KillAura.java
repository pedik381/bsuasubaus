package betelgeise.hack.module.modules;

import betelgeise.hack.module.Module;
import betelgeise.hack.module.Category;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.utils.RotationUtils;
import betelgeise.hack.utils.TimerBalance;
import betelgeise.hack.utils.TimerUtil;
import com.google.common.eventbus.Subscribe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class KillAura extends Module {

    public static LivingEntity lasttarget;

    public ModeSetting RotMode = new ModeSetting("Rotation Mode", "MatrixHard", "MatrixHard", "PolarStrict", "GrimStrict", "NoRot");
    public BooleanSetting moveFix = new BooleanSetting("Movement Fix", true);
    public BooleanSetting critsMiniJump = new BooleanSetting("Crits miniJump", false);
    public BooleanSetting crits = new BooleanSetting("Crits 1.8 pvp", true);
    public BooleanSetting crits1122 = new BooleanSetting("crits for 1.12.2 pvp", false);
    public NumberSetting minCPS = new NumberSetting("Min CPS", 12.0, 30.0, 1.0, 0.5);
    public NumberSetting maxCPS = new NumberSetting("Max CPS", 15.0, 30.0, 1.0, 0.5);
    public NumberSetting range = new NumberSetting("Range", 3.6, 5.0, 1.0, 0.1);

    private long lastAttackTime;
    private long nextDelay;
    
    private float serverYaw;
    private float serverPitch;
    private double randomWalkX, randomWalkY, randomWalkZ;
    private int tickCounter;
    
    private boolean needOvershoot = false;
    private float overshootYaw = 0.0f;
    private float overshootPitch = 0.0f;
    private LivingEntity prevTarget = null;

    private int critTicks = 0;

    public KillAura() {
        super("KillAura", Category.FIGHT);
        addSettings(RotMode, moveFix, critsMiniJump, crits1122, crits, minCPS, maxCPS, range);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        lasttarget = null;
        prevTarget = null;
        if (mc.player != null) {
            serverYaw = mc.player.getYRot();
            serverPitch = mc.player.getXRot();
        }
        tickCounter = 0;
        needOvershoot = true;
        critTicks = 0;
        lastAttackTime = System.currentTimeMillis();
        calculateNextDelay();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lasttarget = null;
    }

    private float[] calculateHardwareRotations(float currentYaw, float currentPitch, float targetYaw, float targetPitch, float speedFactor) {
        double sensitivity = mc.options.sensitivity().get();
        if (sensitivity <= 0.0) sensitivity = 0.001;
        
        float f = (float) (sensitivity * 0.6F + 0.2F);
        float f1 = f * f * f * 8.0F;
        float f2 = f1 * 0.15F;

        float yawDiff = Mth.wrapDegrees(targetYaw - currentYaw);
        float pitchDiff = targetPitch - currentPitch;

        int mouseX = Math.round((yawDiff / f2) * speedFactor);
        int mouseY = Math.round((pitchDiff / f2) * speedFactor);

        float finalYaw = currentYaw + (float) mouseX * f2;
        float finalPitch = currentPitch + (float) mouseY * f2;

        return new float[]{finalYaw, Mth.clamp(finalPitch, -90.0f, 90.0f)};
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.level == null) return;

        findTarget();

        if (critTicks > 0) {
            critTicks--;
        }

        if (lasttarget == null) {
            serverYaw = mc.player.getYRot();
            serverPitch = mc.player.getXRot();
            prevTarget = null;
            return;
        }

        tickCounter++;
        
        if (lasttarget != prevTarget) {
            needOvershoot = true;
            overshootYaw = (float) ((Math.random() - 0.5) * 6.5);
            overshootPitch = (float) ((Math.random() - 0.5) * 4.0);
            prevTarget = lasttarget;
        }

        if (tickCounter % 3 == 0) {
            randomWalkX = (Math.random() - 0.5) * lasttarget.getBbWidth() * 0.6;
            randomWalkZ = (Math.random() - 0.5) * lasttarget.getBbWidth() * 0.6;
            randomWalkY = lasttarget.getBbHeight() * (0.35 + Math.random() * 0.4);
        }

        double tX = lasttarget.getX() + randomWalkX;
        double tZ = lasttarget.getZ() + randomWalkZ;
        double tY = lasttarget.getY() + randomWalkY;

        double dX = tX - mc.player.getX();
        double dZ = tZ - mc.player.getZ();
        double dY = tY - (mc.player.getY() + mc.player.getEyeHeight());
        double dist = Math.sqrt(dX * dX + dZ * dZ);

        float perfectYaw = (float) (Math.toDegrees(Math.atan2(dZ, dX)) - 90.0);
        float perfectPitch = (float) (-Math.toDegrees(Math.atan2(dY, dist)));

        String mode = RotMode.getMode();
        float[] targetRots;

        switch (mode) {
            case "MatrixHard": {
                double timerSpeed = Math.max(0.1, TimerUtil.getTimerspeed());
                float timerFactor = (float) (1.0 / Math.sqrt(timerSpeed));

                if (needOvershoot) {
                    perfectYaw += overshootYaw;
                    perfectPitch += overshootPitch;
                    overshootYaw *= 0.4f;
                    overshootPitch *= 0.4f;
                    if (Math.abs(overshootYaw) < 0.2f) needOvershoot = false;
                }

                float yawDiff = Math.abs(Mth.wrapDegrees(perfectYaw - serverYaw));
                float speedFactor = (float) (1.0 / (1.0 + Math.exp(-0.25 * (yawDiff - 4.5))));
                speedFactor = Mth.clamp(speedFactor, 0.15f, 0.85f);

                perfectYaw += (float) (Math.sin(tickCounter * 0.85) * 0.12);
                perfectPitch += (float) (Math.cos(tickCounter * 0.65) * 0.08);

                float maxYawStep = (float) ((80.0f - Math.random() * 0.5f) * timerFactor);
                float maxPitchStep = (float) ((15.0f - Math.random() * 0.5f) * timerFactor);

                float deltaYaw = Mth.wrapDegrees(perfectYaw - serverYaw);
                float deltaPitch = perfectPitch - serverPitch;

                deltaYaw = Mth.clamp(deltaYaw, -maxYawStep, maxYawStep);
                deltaPitch = Mth.clamp(deltaPitch, -maxPitchStep, maxPitchStep);

                float limitedTargetYaw = serverYaw + deltaYaw;
                float limitedTargetPitch = serverPitch + deltaPitch;

                targetRots = calculateHardwareRotations(serverYaw, serverPitch, limitedTargetYaw, limitedTargetPitch, speedFactor);
                serverYaw = targetRots[0];
                serverPitch = targetRots[1];

                break;
            }

            case "PolarStrict": {
                boolean raytraced = isRaytraceIntersecting(lasttarget, serverYaw, serverPitch, range.getValue());
                float currentSpeed = raytraced ? (0.08f + (float)Math.random() * 0.07f) : (0.45f + (float)Math.random() * 0.15f);
                
                currentSpeed *= (float) (1.0 / Math.sqrt(TimerUtil.getTimerspeed()));

                if (raytraced && tickCounter % 7 == 0) {
                    currentSpeed = 0.01f;
                }

                targetRots = calculateHardwareRotations(serverYaw, serverPitch, perfectYaw, perfectPitch, currentSpeed);
                serverYaw = targetRots[0];
                serverPitch = targetRots[1];
                break;
            }

            case "GrimStrict": {
                double predictFactor = 0.55; 
                double pX = lasttarget.getX() + (lasttarget.getX() - lasttarget.xo) * predictFactor;
                double pZ = lasttarget.getZ() + (lasttarget.getZ() - lasttarget.zo) * predictFactor;
                double pY = lasttarget.getY() + (lasttarget.getY() - lasttarget.yo) * predictFactor + (lasttarget.getBbHeight() * 0.5);

                double gdX = pX - mc.player.getX();
                double gdZ = pZ - mc.player.getZ();
                double gdY = pY - (mc.player.getY() + mc.player.getEyeHeight());
                double gDist = Math.sqrt(gdX * gdX + gdZ * gdZ);

                float grimYaw = (float) (Math.toDegrees(Math.atan2(gdZ, gdX)) - 90.0);
                float grimPitch = (float) (-Math.toDegrees(Math.atan2(gdY, gDist)));

                targetRots = calculateHardwareRotations(serverYaw, serverPitch, grimYaw, grimPitch, 1.0f);
                serverYaw = targetRots[0];
                serverPitch = targetRots[1];
                break;
            }
        }

        if (!mode.equalsIgnoreCase("NoRot")) {
            event.setYaw(serverYaw);
            event.setPitch(serverPitch);
            
            if (moveFix.isEnabled()) {
                doMovementFix(event, serverYaw);
            }
        }

        if (isRaytraceIntersecting(lasttarget, serverYaw, serverPitch, range.getValue())) {
            handleAttack();
        }
    }

    private boolean isRaytraceIntersecting(LivingEntity target, float yaw, float pitch, double attackRange) {
        if (mc.player == null) return false;
        Vec3 eyePos = mc.player.getEyePosition(1.0f);
        float f = Mth.cos(-yaw * 0.017453292f - 3.1415927f);
        float f1 = Mth.sin(-yaw * 0.017453292f - 3.1415927f);
        float f2 = -Mth.cos(-pitch * 0.017453292f);
        float f3 = Mth.sin(-pitch * 0.017453292f);
        Vec3 lookVec = new Vec3(f1 * f2, f3, f * f2);
        Vec3 endPos = eyePos.add(lookVec.x * attackRange, lookVec.y * attackRange, lookVec.z * attackRange);
        AABB targetBox = target.getBoundingBox().inflate(0.02);
        return targetBox.clip(eyePos, endPos).isPresent();
    }

    private void doMovementFix(EventMotion event, float targetYaw) {
        float fmf = mc.player.input.forwardImpulse;
        float fms = mc.player.input.leftImpulse;
        if (fmf == 0.0F && fms == 0.0F) return;

        float playerYaw = mc.player.getYRot();
        float playerDirection = getDirection(playerYaw, fmf, fms);

        float closestDiff = Float.MAX_VALUE;
        float bestForward = fmf;
        float bestStrafe = fms;

        for (float movementForward = -1.0F; movementForward <= 1.0F; movementForward += 1.0F) {
            for (float movementSideways = -1.0F; movementSideways <= 1.0F; movementSideways += 1.0F) {
                if (movementForward != 0.0F || movementSideways != 0.0F) {
                    float predictDirection = getDirection(targetYaw, movementForward, movementSideways);
                    float diff = Math.abs(Mth.wrapDegrees(playerDirection - predictDirection));
                    if (diff < closestDiff) {
                        closestDiff = diff;
                        bestForward = movementForward;
                        bestStrafe = movementSideways;
                    }
                }
            }
        }

        if (bestForward <= 0.0F) {
            mc.player.setSprinting(false);
        }

        mc.player.input.forwardImpulse = bestForward;
        mc.player.input.leftImpulse = bestStrafe;

        Input oldInput = mc.player.input.keyPresses;
        mc.player.input.keyPresses = new Input(
            bestForward > 0.0F,
            bestForward < 0.0F,
            bestStrafe > 0.0F,
            bestStrafe < 0.0F,
            oldInput.jump(),
            oldInput.shift(),
            oldInput.sprint()
        );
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

    private void handleAttack() {
        long adjustedDelay = nextDelay;
        float timerSpeed = TimerUtil.getTimerspeed();
        if (timerSpeed > 0.0F) {
            adjustedDelay = (long) (nextDelay / timerSpeed);
        }

        if (System.currentTimeMillis() - lastAttackTime >= adjustedDelay) {
            if (!crits1122.isEnabled() && !critsMiniJump.isEnabled()) {
                executeAttack();
                return;
            }
            boolean hasCritAttacked = false;
            BlockPos headPos = BlockPos.containing(mc.player.getX(), mc.player.getY() + 2.0, mc.player.getZ());

            if (critsMiniJump.isEnabled() && mc.player.onGround() && critTicks == 0) {
                double px = mc.player.getX();
                double py = mc.player.getY();
                double pz = mc.player.getZ();
                
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(px, py + 0.11, pz, false, false));
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(px, py + 0.11005, pz, false, false));
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(px, py + 0.0004, pz, false, false));
                
                critTicks = 2;
                executeAttack();
            } else if (!critsMiniJump.isEnabled() && !crits1122.isEnabled() && crits.isEnabled() && mc.player.onGround()) {
                executeAttack();
            } else if (!critsMiniJump.isEnabled() && crits1122.isEnabled() && mc.player.getDeltaMovement().y < -0.08 && !hasCritAttacked) {
                executeAttack();
                hasCritAttacked = true;
            }
        }
    }

    private void executeAttack() {
        mc.getConnection().send(ServerboundInteractPacket.createAttackPacket(lasttarget, mc.player.isShiftKeyDown()));
        mc.player.swing(InteractionHand.MAIN_HAND);
        lastAttackTime = System.currentTimeMillis();
        calculateNextDelay();
    }

    private void calculateNextDelay() {
        double min = minCPS.getValue();
        double max = maxCPS.getValue();
        if (min > max) {
            double temp = min;
            min = max;
            max = temp;
        }
        double cps = min + Math.random() * (max - min);
        nextDelay = (cps <= 0) ? 1000L : (long) (1000.0 / cps);
    }

    private void findTarget() {
        lasttarget = null;
        double closestDist = range.getValue();
        if (mc.level == null || mc.player == null) return;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof LivingEntity && entity != mc.player) {
                LivingEntity living = (LivingEntity) entity;
                if (living.isAlive()) {
                    double dist = mc.player.distanceTo(living);
                    if (dist < closestDist) {
                        closestDist = dist;
                        lasttarget = living;
                    }
                }
            }
        }
    }
}