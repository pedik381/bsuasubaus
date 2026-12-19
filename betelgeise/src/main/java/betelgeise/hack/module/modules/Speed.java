package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerUtil;
import betelgeise.hack.utils.a;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public final class Speed extends Module {

    private final TimerUtil pulseTimer = new TimerUtil();
    private final AtomicInteger transactionId = new AtomicInteger(-1);
    private final CopyOnWriteArrayList<Packet<?>> packetBuffer = new CopyOnWriteArrayList<>();
    private final java.util.List<ServerboundPongPacket> delayedPongs = new ArrayList<>();

    public Speed() {
        super("Speed", Category.MOVE);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        packetBuffer.clear();
        pulseTimer.reset();
    }

    @Override
    public void onDisable() {
    	TimerUtil.setTimer(1);
        super.onDisable();
    }

    @Subscribe
    public void onMotion(EventMotion e) {
        if (mc.player == null) return;
        MovementUtils.setSpeed2(0.2);
        if (mc.player.getDeltaMovement().y < - 0.08f) {
        	TimerUtil.setTimer(1.9f);
        	mc.player.setSprinting(false);
        } else {
        	mc.player.setSprinting(true);
        	TimerUtil.setTimer(1.6f);
        	mc.player.setOnGround(true);
        }
        if(mc.player.verticalCollision) {
        	a.motionY(0.42f);
        }
    }
    
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.getConnection() == null) return;

        Packet<?> packet = event.getPacket();

        if (packet instanceof ServerboundPongPacket wrapper) {
            if (wrapper.getId() != transactionId.get()) {
                event.setCancelled(true);               
                transactionId.set(wrapper.getId());
                delayedPongs.add(wrapper);
            }
        }
    }
}