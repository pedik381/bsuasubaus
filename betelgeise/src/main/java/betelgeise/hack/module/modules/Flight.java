package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public final class Flight extends Module {

    private int tpID = -1;
    private final Set<ServerboundMovePlayerPacket> allowedPackets = new HashSet<>();
    private final HashMap<Integer, Vec3> allowedPositions = new HashMap<>();

    public Flight() {
        super("Packet Fly", Category.MOVE);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        tpID = -1;
    }

    @Override
    public void onDisable() {
        allowedPackets.clear();
        allowedPositions.clear();
        super.onDisable();
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.level == null) return;

        double motionX, motionY, motionZ;
        boolean antiKicking = false;

        boolean insideBlock = mc.level.noCollision(mc.player, mc.player.getBoundingBox());

        if (mc.player.tickCount % 10 == 0 && insideBlock) {
            motionY = -0.04;
            antiKicking = true;
        } else {
            if (mc.options.keyJump.isDown()) {
                motionY = 0.0624;
            } else if (mc.options.keyShift.isDown()) {
                motionY = -0.0624;
            } else {
                motionY = 0;
            }
        }

        double motionH = insideBlock ? 0.0624 : 0.2873;
        boolean isMoving = mc.player.xxa != 0 || mc.player.zza != 0;

        if (!insideBlock && isMoving) {
            motionY = Math.min(0, motionY);
        }

        double[] dir = new double[]{0, 0};
        if (isMoving) {
            float strafe = mc.player.xxa;
            float forward = mc.player.zza;
            float yaw = mc.player.getYRot();

            if (forward != 0) {
                if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
                else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
                strafe = 0;
                if (forward > 0) forward = 1;
                else if (forward < 0) forward = -1;
            }
            if (strafe > 0) strafe = 1;
            else if (strafe < 0) strafe = -1;

            double cos = Math.cos(Math.toRadians(yaw + 90));
            double sin = Math.sin(Math.toRadians(yaw + 90));
            dir[0] = (forward * motionH * cos + strafe * motionH * sin);
            dir[1] = (forward * motionH * sin - strafe * motionH * cos);
        }

        motionX = dir[0];
        motionZ = dir[1];

        Vec3 motion = sendPackets(motionX, motionY, motionZ, antiKicking);
        mc.player.setDeltaMovement(motion.x, motion.y, motion.z);
        mc.player.noPhysics = true;
    }

    private Vec3 sendPackets(double motionX, double motionY, double motionZ, boolean antiKick) {
        double x = mc.player.getX() + motionX;
        double y = mc.player.getY() + motionY;
        double z = mc.player.getZ() + motionZ;

        ServerboundMovePlayerPacket.Pos packet = new ServerboundMovePlayerPacket.Pos(x, y, z, true, false);
        ServerboundMovePlayerPacket.Pos bounds = new ServerboundMovePlayerPacket.Pos(x, y + 512, z, true, false);

        allowedPackets.add(packet);
        allowedPackets.add(bounds);

        mc.getConnection().send(packet);
        mc.getConnection().send(bounds);

        if (tpID >= 0) {
            tpID++;
            mc.getConnection().send(new ServerboundAcceptTeleportationPacket(tpID));
            allowedPositions.put(tpID, new Vec3(x, y, z));
        }

        return new Vec3(motionX, antiKick ? motionY : motionY, motionZ);
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacket() instanceof ServerboundMovePlayerPacket packet) {
            if (!allowedPackets.contains(packet)) {
                event.setCancelled(true);
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket packet) {
            int id = packet.id();
            Vec3 packetPos = packet.change().position();
            
            if (allowedPositions.containsKey(id)) {
                Vec3 expectedPos = allowedPositions.get(id);
                if (expectedPos.x == packetPos.x && expectedPos.y == packetPos.y && expectedPos.z == packetPos.z) {
                    allowedPositions.remove(id);
                    mc.getConnection().send(new ServerboundAcceptTeleportationPacket(id));
                    event.setCancelled(true);
                    return;
                }
            }
            tpID = id;
            mc.getConnection().send(new ServerboundAcceptTeleportationPacket(id));
        }
    }
}