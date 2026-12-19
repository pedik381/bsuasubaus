package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;

import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.event.PacketSendEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.NumberSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerUtil;
import betelgeise.hack.utils.a;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;

public class Long2 extends Module {
	
	public boolean flag;
    private double X, Y, Z;
	public final NumberSetting speed = new NumberSetting("speed", 5, 5, 0, 0.5f);
	public boolean boost1;
	public boolean boost2;

	public Long2() {
		super("Long JumpM", Category.MOVE);
		addSettings(speed);
	}
	
	@Subscribe
	public void onMot(EventMotion e) {
		if(mc.player.verticalCollision) {
			a.motionY(0.42);
		}
		if(mc.player.getDeltaMovement().y < - 0.39f) {
			a.motionY(0.42);
			MovementUtils.setSpeed(speed.getValue().floatValue());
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
    public void onDisable() {
    	super.onDisable();
    }
}
