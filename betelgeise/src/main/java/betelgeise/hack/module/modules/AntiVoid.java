package betelgeise.hack.module.modules;

import betelgeise.hack.module.Module;
import betelgeise.hack.module.Category;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerUtil;
import betelgeise.hack.utils.a;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.event.PacketSendEvent;

import com.google.common.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.phys.Vec3;

public class AntiVoid extends Module {

    public NumberSetting fallDist = new NumberSetting("Fall Distance", 1.0, 10.0, 1.0, 0.5);
    private boolean start = false;
    private boolean jumped = false;
	public boolean flag;
    private double X, Y, Z;
    public AntiVoid() {
        super("AntiVoid", Category.MOVE);
        addSettings(fallDist);
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (mc.player == null || mc.level == null) return;
        if (event.isPre()) {
            if (!start && mc.player.getDeltaMovement().y < -0.8f) {
                if (isAboveVoid()) {
                    event.setOnGround(true);
                    event.setOnGround(false);
                    mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, 0.0, mc.player.getDeltaMovement().z);
                    mc.options.keyUp.setDown(true);
                    start = true;
                    jumped = false;
                } else {
                    mc.options.keyUp.setDown(false);
                }
            }
            if (start) {
                if (!jumped && mc.player.hurtTime > 0) {
                    mc.player.jumpFromGround();
                    jumped = true;
                }
                if (jumped && mc.player.getDeltaMovement().y < 0.0f) {
                    TimerUtil.setTimer(1);
                    MovementUtils.setSpeed(4);
                }
            }
        }
    }
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
    	Packet<?> packet = event.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket.PosRot && flag) {
            mc.player.setDeltaMovement(X, Y, Z);
            flag = false;
            toggle();
        }
    }
    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
            flag = true;
            Vec3 motion = mc.player.getDeltaMovement();
            X = motion.x;
            Y = 0.42;
            Z = motion.z;
        }
    }

    private boolean isAboveVoid() {
        int minBuildHeight = mc.level.getHeight();
        int playerBlockY = BlockPos.containing(mc.player.getX(), mc.player.getY(), mc.player.getZ()).getY();

        for (int y = playerBlockY - 1; y >= minBuildHeight; y--) {
            BlockPos pos = BlockPos.containing(mc.player.getX(), y, mc.player.getZ());
            if (!(mc.level.getBlockState(pos).getBlock() instanceof AirBlock)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public void onEnable() {
    	start = false;
    	jumped = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
    	start = false;
    	jumped = false;
        TimerUtil.setTimer(1.0F);
        super.onDisable();
    }
}