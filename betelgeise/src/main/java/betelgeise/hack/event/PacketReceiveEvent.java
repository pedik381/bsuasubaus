package betelgeise.hack.event;

import net.minecraft.network.protocol.Packet;

public class PacketReceiveEvent extends Event {
    private Packet<?> packet;

    public PacketReceiveEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }
}