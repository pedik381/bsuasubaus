package betelgeise.hack.module;
 
import betelgeise.hack.b;
import betelgeise.hack.settings.Setting;
import betelgeise.hack.utils.IMinecraft;
 
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
 
public class Module implements IMinecraft {
    public String name;
    public int key;
    public boolean enable;
    public Category category;
    public float animAlpha;
    public List<Setting> settings = new ArrayList<>();
 
    public Module(String name, Category category) {
        this.name = name;
        this.key = 0;
        this.category = category;
        this.enable = false;
    }
 
    public void addSettings(Setting... s) {
        settings.addAll(Arrays.asList(s));
    }
 
    public void onEnable() {
        enable = true;
        b.instance.eventBus.register(this);
    }
 
    public void onDisable() {
        enable = false;
        b.instance.eventBus.unregister(this);
    }
 
    public void toggle() {
        if (enable) onDisable();
        else onEnable();
    }
}
 