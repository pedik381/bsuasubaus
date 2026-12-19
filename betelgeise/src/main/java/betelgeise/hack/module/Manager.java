package betelgeise.hack.module;

import com.google.common.eventbus.Subscribe;

import betelgeise.hack.b;
import betelgeise.hack.event.EventKey;
import net.minecraft.client.Minecraft;
import betelgeise.hack.module.modules.*;
import betelgeise.hack.module.modules.Long;

import java.util.ArrayList;
import java.util.List;

public class Manager {

    public List<Module> modules = new ArrayList<>();

    public void initModule() {
        modules.add(new AimAssist());
        modules.add(new AntiVoid());
        modules.add(new AutoLeave());
        modules.add(new AntiBan());
        modules.add(new Glide());
        modules.add(new Strafe());
        modules.add(new MHighJump());
        modules.add(new HighJump());
        modules.add(new Long());
        modules.add(new Long2());
        modules.add(new MFlight());
        modules.add(new Flight());
        modules.add(new Speed());
        modules.add(new Scaffold());
        modules.add(new KillAura());
        modules.add(new TargetHud());
        modules.add(new ModuleList());
        modules.add(new watermark());
        modules.add(new Keybinds());
        modules.add(new Potions());
        modules.add(new Sprint());
        modules.add(new Timer());
        modules.add(new Velocity());
        modules.add(new AirJump());
        modules.add(new PostProcessing());
        modules.add(new MBlockFly());
        modules.add(new SelfDamage());

        b.instance.eventBus.register(this);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (m.getClass() == clazz) {
                return (T) m;
            }
        }
        return null;
    }

    @Subscribe
    public void onKeyToggle(EventKey eventKey) {
        if (Minecraft.getInstance().screen != null) return;

        for (Module f : modules) {
            if (eventKey.key == f.key) {
                f.toggle();
            }
        }
    }
}