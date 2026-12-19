package betelgeise.hack.event;

import net.minecraft.network.protocol.Packet;

public class PacketSendEvent extends Event {
    private Packet<?> packet;
    private boolean cancelled;

    public PacketSendEvent(Packet<?> packet) {
        this.packet = packet;
        this.cancelled = false;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}