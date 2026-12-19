package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventTick;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.NumberSetting;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public class AutoLeave extends Module {
	int flagskip = 0;
	int index1;
	int index2;
	int index3;
	int index4;
	int index5;
	int index6;
	int index7;
	int index8;
	double indexd1;
	double indexd2;
	double indexd3;
	double indexd4;
	double indexd5;
	double indexd6;
	double indexd7;
	double indexd8;
	int PacketC0FCount;
	int PacketC00Count;
	int PacketCount;

	private final NumberSetting hp = new NumberSetting("hp", 3.0, 10.0, 0.5, 0.5);

	public AutoLeave() {
		super("Auto Leave", Category.FIGHT);
		addSettings(hp);
	}

	@Override
	public void onEnable() {
		this.PacketCount = 0;
		this.PacketC0FCount = 0;
		this.PacketC00Count = 0;
		this.index1 = 0;
		this.index2 = 0;
		this.index3 = 0;
		this.index4 = 0;
		this.index5 = 0;
		this.index6 = 0;
		this.index7 = 0;
		this.index8 = 0;
		this.indexd1 = 0.0;
		this.indexd2 = 0.0;
		this.indexd4 = mc.player.getX();
		this.indexd5 = mc.player.getY();
		this.indexd6 = mc.player.getZ();
		this.indexd7 = (double)mc.player.getYRot();
		this.indexd8 = (double)mc.player.getXRot();
		if (mc.player.onGround()) {
			this.indexd3 = 1.0;
		} else {
			this.indexd3 = 0.0;
		}
		super.onEnable();
	}

	@Subscribe
	public void onTick(EventTick e) {
		if (mc.player == null) return;

		if (this.index1 > 7 && this.index3 >= 1) {
			this.index3--;
		}

		if (this.index3 <= 3 && mc.player.onGround()) {
			this.index7 = 0;
			this.PacketCount = 0;
			this.index1 = 0;
			this.indexd4 = mc.player.getX();
			this.indexd5 = mc.player.getY();
			this.indexd6 = mc.player.getZ();
			this.indexd7 = (double)mc.player.getYRot();
			this.indexd8 = (double)mc.player.getXRot();
			if (mc.player.onGround()) {
				this.indexd3 = 1.0;
			} else {
				this.indexd3 = 0.0;
			}
		}
		this.index1++;

		if ((mc.player.getHealth() / 2) <= hp.getValue().floatValue()) {
			long time = System.currentTimeMillis() / 1000;
			mc.player.jumpFromGround();
			mc.player.connection.send(new ServerboundMovePlayerPacket.PosRot(this.indexd4 + -.0, this.indexd5 + 0.42, this.indexd6 + -.0, mc.player.getYRot(), mc.player.getXRot(), false, false));
			this.index3++;
			this.index4 = 0;
			this.index7++;
			this.index4 = 0;
		}
	}
}