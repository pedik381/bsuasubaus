package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventUpdate;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.a;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class HighJump extends Module {

    public HighJump() {
        super("HighJump", Category.MOVE);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (mc.player == null) return;
        if (mc.player.onGround()) {
            mc.player.setOnGround(false);       
            a.motionY(0.0);
        } else {
            a.motionY(0.999);
            toggle();
        }
    }
}