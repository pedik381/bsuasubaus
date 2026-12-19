package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventTick;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.NumberSetting;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class Glide extends Module {

    public final NumberSetting fallSpeed = new NumberSetting("Fall Speed", 0.125, 1.0, 0.01, 0.01);

    private int tpID = -1;
    private final Set<ServerboundMovePlayerPacket> allowedCPacketPlayers = new HashSet<>();
    private final HashMap<Integer, Vec3> allowedPositionsAndIDs = new HashMap<>();

    public Glide() {
        super("Glide", Category.MOVE);
        addSettings(fallSpeed);
    }

    @Override
    public void onDisable() {
        mc.level.tickRateManager().setTickRate(20.0F);
        allowedCPacketPlayers.clear();
        allowedPositionsAndIDs.clear();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        tpID = -1;
        super.onEnable();
    }

    @Subscribe
    public void onTick(EventTick event) {
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            return;
        }

        if (mc.player.onGround()) {
            return;
        }

        double motionX = mc.player.getDeltaMovement().x;
        double motionY = -0.0001f;
        double motionZ = mc.player.getDeltaMovement().z;

        Vec3 pos = mc.player.position().add(motionX, motionY, motionZ);
        
        ServerboundMovePlayerPacket.Pos packet = new ServerboundMovePlayerPacket.Pos(pos.x, pos.y, pos.z, true, mc.player.horizontalCollision);
        ServerboundMovePlayerPacket.Pos bounds = new ServerboundMovePlayerPacket.Pos(pos.x, pos.y, pos.z, true, mc.player.horizontalCollision);

        allowedCPacketPlayers.add(packet);
        allowedCPacketPlayers.add(bounds);

        mc.getConnection().send(packet);
        mc.getConnection().send(bounds);

        if (tpID >= 0) {
            tpID++;
            mc.getConnection().send(new ServerboundAcceptTeleportationPacket(tpID));
            allowedPositionsAndIDs.put(tpID, pos);
        }

        mc.player.setDeltaMovement(motionX, motionY, motionZ);
        mc.player.noPhysics = true;
    }

    public void handlePacketSend(ServerboundMovePlayerPacket packet, Vec3PacketState state) {
        if (!allowedCPacketPlayers.contains(packet)) {
            state.cancel();
        }
    }

    public void handlePacketReceive(ClientboundPlayerPositionPacket packet, Vec3PacketState state) {
        int id = packet.id();

        if (allowedPositionsAndIDs.containsKey(id)) {
            net.minecraft.world.phys.Vec3 packetPos = packet.change().position();
            if (allowedPositionsAndIDs.get(id).equals(packetPos)) {
                allowedPositionsAndIDs.remove(id);
                mc.getConnection().send(new ServerboundAcceptTeleportationPacket(id));
                state.cancel();
                return;
            }
        }

        tpID = id;
        mc.getConnection().send(new ServerboundAcceptTeleportationPacket(id));
    }

    private interface Vec3PacketState {
        void cancel();
    }
}