package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.EventUpdate;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerUtil;
import betelgeise.hack.utils.a;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public final class MFlight extends Module {

    public final BooleanSetting AutoDamage = new BooleanSetting("Auto Damage", false);
    private final CopyOnWriteArrayList<Packet<?>> packetBuffer = new CopyOnWriteArrayList<>();
    private final TimerUtil bufferTimer = new TimerUtil();
    private final TimerUtil t = new TimerUtil();
    private boolean j = false;
    private final AtomicInteger transactionId = new AtomicInteger(-1);
    private final java.util.List<ServerboundPongPacket> delayedPongs = new ArrayList<>();
    private boolean isDamaged;
    private boolean gotDamage;
    
    private double prevX, prevY, prevZ;
    private boolean hasFlag;

    private boolean hjFlag;
    private int hjDelay, hjRequestFlags;

    public MFlight() {
        super("Flight", Category.MOVE);
        addSettings(AutoDamage);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        isDamaged = false;
        gotDamage = false;
        j = false;
        t.reset();
        packetBuffer.clear();
        bufferTimer.reset();
        hasFlag = false;
        hjFlag = false;
        hjDelay = 0;
        hjRequestFlags = 0;
    }

    @Override
    public void onDisable() {
        a.stop();
        TimerUtil.setTimer(1.0F);
        bufferTimer.reset();
        hjRequestFlags = 0;
        super.onDisable();
    }
    
    @Subscribe
    public void onMotion(EventMotion e) {
        if (mc.player == null) return;
        if (!isDamaged) {
            if (AutoDamage.isEnabled()) {
                if (mc.player.onGround() && !j) {
                    mc.player.setOnGround(false);
                    t.reset();
                    j = true;
                }
                if (j && t.hasTimeElapsed(660, false) && mc.player.verticalCollision) {
                    a.motionY(0.4234f);
                    j = false;
                }
                
                MovementUtils.setSpeed(0.0);
                if (mc.player.getDeltaMovement().y < - 0.08) {
                    dmg();
                    isDamaged = true;
                    bufferTimer.reset();
                }
            } else {
                if (!gotDamage) {
                    if (mc.player.hurtTime > 0) {
                        if (!mc.player.onGround() && mc.player.getDeltaMovement().y < - 0.08) {
                            gotDamage = true;
                        }
                        if (mc.player.onGround()) {
                            mc.player.jumpFromGround();
                        }
                    }
                }
            }
            
            if (!gotDamage) {
                return;
            }
        }
        
        if (mc.options.keyJump.isDown()) {
            if (((hjDelay == 0 && mc.player.getDeltaMovement().y <= 0) || hjFlag)) {
                if (!hjFlag) {
                	dmg();
                    mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, 10.0, mc.player.getDeltaMovement().z);
                    TimerUtil.setTimer(1.0f);
                    hjRequestFlags = 2;
                } else {
                    double prev = (10.0 - 0.08) * 0.98;
                    if (hjRequestFlags == 1) {
                        TimerUtil.setTimer(0.04f);
                        prev = 10.0;
                    }
                    mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, (prev - 0.08) * 0.98, mc.player.getDeltaMovement().z);
                    hjDelay = 0;
                }
                hjDelay = 20;
            }
            
            if (hjDelay > 0) {
                mc.player.setDeltaMovement(0.0, mc.player.getDeltaMovement().y, 0.0);
                MovementUtils.setSpeed(0.0);
                hjDelay--;
            }
            hjFlag = false;
        } else if (mc.options.keyShift.isDown()) {
            TimerUtil.setTimer(1.5f);   
        	if (mc.player.getDeltaMovement().y < - 0.65f) {
                double x = mc.player.getX();
                double y = mc.player.getY();
                double z = mc.player.getZ();
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
                mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, true, false));
            }
        } else {
            TimerUtil.setTimer(15);         
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, -0.000001, mc.player.getDeltaMovement().z);
            MovementUtils.setSpeed2(0.2);
        }

        if (!mc.options.keyShift.isDown() && !mc.options.keyJump.isDown() && bufferTimer.hasTimeElapsed(1425, true)) {
            dmg();
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.getConnection() == null) return;
        if (KillAura.lasttarget != null && KillAura.lasttarget.hurtTime > 0) {
            if (!delayedPongs.isEmpty()) {
                for (ServerboundPongPacket p : delayedPongs) {
                    mc.getConnection().send(p); 
                }
                delayedPongs.clear();
            }
            return; 
        }

        Packet<?> packet = event.getPacket();

        if (packet instanceof ServerboundMovePlayerPacket.PosRot && hasFlag) {
            mc.player.setDeltaMovement(prevX, prevY, prevZ);
            hasFlag = false;
        }

        if (packet instanceof ServerboundPongPacket wrapper) {
            if (wrapper.getId() != transactionId.get()) {
                event.setCancelled(true);                
                transactionId.set(wrapper.getId());
                delayedPongs.add(wrapper);
            }
        }
    }
    
    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;
        if (event.getPacket() instanceof ClientboundSetEntityMotionPacket velocityPacket) {
            if (velocityPacket.getId() == mc.player.getId()) {
                event.setCancelled(true);
            }
        }
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
            hasFlag = true;
            Vec3 motion = mc.player.getDeltaMovement();
            prevX = motion.x;
            prevY = 0.42;
            prevZ = motion.z;

            if (hjRequestFlags != 0) {
                hjRequestFlags--;
                hjFlag = true;
            }
        }
    }

    private void dmg() {
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        for (int i = 0; i < 50; i++) {
            mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0624, z, false, false));
            mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        }
        mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        mc.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, true, false));
    }
}