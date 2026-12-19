package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;

import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.EventUpdate;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerBalance;
import betelgeise.hack.utils.TimerUtil;
import betelgeise.hack.utils.a;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Timer extends Module {

    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 100.0, 0.1, 0.1);
    public BooleanSetting tp = new BooleanSetting("teleport", true);
    private final AtomicInteger transactionId = new AtomicInteger(-1);
    private final CopyOnWriteArrayList<Packet<?>> packetBuffer = new CopyOnWriteArrayList<>();
    private final java.util.List<ServerboundPongPacket> delayedPongs = new ArrayList<>();
    private final TimerUtil t = new TimerUtil();

    public Timer() {
        super("Timer", Category.PLAYER);
        addSettings(speed, tp);
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        packetBuffer.clear();
        t.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        mc.level.tickRateManager().setTickRate(20.0F);
    	a.stop();
    	mc.player.setOnGround(false);
        TimerUtil.resetTimer();
    }

    @Subscribe
    public void onMotion(EventMotion e) {
        if (mc.player == null) return;
        if (!t.hasTimeElapsed(1000, false)) {
        	mc.player.setOnGround(false);
        MovementUtils.setSpeed2(0.2);
        } else {
            MovementUtils.setSpeed2(0.28);
            }
        
        if(tp.isEnabled()) {
        mc.level.tickRateManager().setTickRate(2.0F);
        }
        TimerUtil.setTimer((float) (speed.getValue().floatValue()));
        if (mc.options.keyJump.isDown() && mc.player.verticalCollision && mc.player.getDeltaMovement().y <= 0) {
            mc.player.setOnGround(false);
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, 0.42, mc.player.getDeltaMovement().z);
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