package betelgeise.hack;

import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import org.lwjgl.glfw.GLFW;
import betelgeise.hack.clickGui.ClickGui;
import betelgeise.hack.event.EventKey;
import betelgeise.hack.module.Manager;
import betelgeise.hack.utils.IMinecraft;
import betelgeise.hack.utils.font.FontManager;
import net.minecraft.client.Minecraft;

public class b implements IMinecraft {

    public static String NAME = "betelgeise";
    public static String VERSION = "0.1";

    public static b instance;
    public EventBus eventBus = new EventBus();

    public Manager manager;
    public ClickGui clickGui;
    public static FontManager fontManager;

    public static void init() {
        if (instance == null) {
            instance = new b();
            instance.startClient();
        }
    }

    public b() {
        instance = this;
        eventBus.register(this);
    }

    public void startClient() {
        fontManager = new FontManager();
        manager = new Manager();
        manager.initModule();
    }

    @Subscribe
    public void onKey(EventKey e) {
        if (e.key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            if (manager == null) return;

            Minecraft.getInstance().execute(() -> {
                if (clickGui == null) {
                    clickGui = new ClickGui();
                }
                
                if (!(Minecraft.getInstance().screen instanceof ClickGui)) {
                    Minecraft.getInstance().setScreen(clickGui);
                }
            });
        }
    }
}