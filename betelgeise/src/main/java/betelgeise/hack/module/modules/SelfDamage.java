package betelgeise.hack.module.modules;

import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class SelfDamage extends Module {

	public SelfDamage() {
		super("Self Damage", Category.PLAYER);
	}

	@Override
	public void onEnable() {
		super.onEnable();
		if (mc.player == null || mc.getConnection() == null) {
			this.toggle();
			return;
		}

		final double x = mc.player.getX();
		final double y = mc.player.getY();
		final double z = mc.player.getZ();
		final float yaw = mc.player.getYRot();
		final float pitch = mc.player.getXRot();

		new Thread(() -> {
			try {
				for (int i = 0; i < 35; i++) {
					double offset = (i % 2 == 0) ? 0.0626 : 0.0;
					double xOffset = x + (i * 0.00001);

					mc.getConnection().send(new ServerboundMovePlayerPacket.PosRot(
						xOffset, y + offset, z, yaw, pitch, false, false
					));
					
					Thread.sleep(4);
				}
				
				mc.getConnection().send(new ServerboundMovePlayerPacket.PosRot(
					x, y, z, yaw, pitch, true, false
				));
				
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}).start();

		this.toggle();
	}
}