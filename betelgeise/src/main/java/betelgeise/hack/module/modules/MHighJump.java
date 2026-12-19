package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.TimerUtil;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;

public final class MHighJump extends Module {

	public final ModeSetting mode = new ModeSetting("Mode", "Matrix", "Matrix");
	public boolean flag;
	public int delay, requestFlags;

	public MHighJump() {
		super("HighJump", Category.MOVE);
		addSettings(mode);
	}

	@Override
	public void onEnable() {
		super.onEnable();
		flag = false;
		delay = 0;
		requestFlags = 0;
	}

	@Override
	public void onDisable() {
		requestFlags = 0;
		TimerUtil.setTimer(1.0f);
		super.onDisable();
	}

	@Subscribe
	public void onMotion(EventMotion e) {
		if (mc.player == null) return;
		
		TimerUtil.setTimer(0.3f);
		if (((delay == 0 && mc.player.getDeltaMovement().y <= 0) || flag)) {
			if (!flag) {
				mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, 10.0, mc.player.getDeltaMovement().z);
				requestFlags = 2;
			} else {
				double prev = (9.0 - 0.08) * 0.98;
				if (requestFlags == 1) {
					prev = 9.0;
				}
				mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, (prev - 0.08) * 0.98, mc.player.getDeltaMovement().z);
				delay = 0;
			}
			delay = 20;
		}
		
		if (delay > 0) {
			mc.player.setDeltaMovement(0.0, mc.player.getDeltaMovement().y, 0.0);
			MovementUtils.setSpeed(0.0);
			delay--;
		}
		flag = false;
	}

	@Subscribe
	public void onPacketReceive(PacketReceiveEvent event) {
		if (mc.player == null) return;
		
		if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
			if (requestFlags == 0) {
				return;
			}
			requestFlags--;
			flag = true;
		}
	}
}