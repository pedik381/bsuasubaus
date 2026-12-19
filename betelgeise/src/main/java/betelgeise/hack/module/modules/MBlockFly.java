package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MBlockFly extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Smart", "Smart", "Normal");
    private final NumberSetting intervalMs = new NumberSetting("Interval", 500, 5000, 50, 1);
    private final NumberSetting maxQueueSize = new NumberSetting("MaxQueueSize", 1000, 5000, 100, 1);
    private final BooleanSetting debug = new BooleanSetting("Debug", false);

    private final Queue<Packet<?>> storedPackets = new LinkedList<>();
    private final AtomicBoolean sending = new AtomicBoolean(false);
    private final Random random = new Random();
    private long lastPulseTime = 0L;
    private int currentPulseDelayMs = 0;

    public MBlockFly() {
        super("BlockFly", Category.MOVE);
        addSettings(mode, intervalMs, maxQueueSize, debug);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.getConnection() == null) {
            toggle();
            return;
        }
        super.onEnable();
        storedPackets.clear();
        sending.set(false);
        lastPulseTime = System.currentTimeMillis();
        currentPulseDelayMs = mode.getMode().equals("Smart") ? rand(150, 250) : (int) intervalMs.getValue().doubleValue();
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        sending.set(true);
        flushPackets();
        sending.set(false);
        super.onDisable();
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null) return;

        long now = System.currentTimeMillis();
        if (now - lastPulseTime >= currentPulseDelayMs && !storedPackets.isEmpty()) {
            flushPackets();
            lastPulseTime = now;
            currentPulseDelayMs = mode.getMode().equals("Smart") ? rand(150, 250) : (int) intervalMs.getValue().doubleValue();
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.getConnection() == null || sending.get()) return;

        Packet<?> packet = event.getPacket();

        if (packet instanceof ServerboundClientCommandPacket || packet instanceof ServerboundKeepAlivePacket) {
            return;
        }

        if (storedPackets.size() >= maxQueueSize.getValue()) {
            return;
        }

        event.setCancelled(true);
        storedPackets.add(packet);
    }

    private int flushPackets() {
        if (mc.getConnection() == null) return 0;

        sending.set(true);
        int flushedCount = 0;
        while (!storedPackets.isEmpty()) {
            Packet<?> packet = storedPackets.poll();
            mc.getConnection().send(packet);
            flushedCount++;
        }

        sending.set(false);
        return flushedCount;
    }

    private int rand(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}