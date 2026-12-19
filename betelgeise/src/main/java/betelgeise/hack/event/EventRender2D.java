package betelgeise.hack.event;

import com.mojang.blaze3d.platform.Window;

import betelgeise.hack.utils.IMinecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public class EventRender2D implements IMinecraft {
    private GuiGraphics guiGraphics;
    private DeltaTracker deltaTracker;

    public EventRender2D(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        this.guiGraphics = guiGraphics;
        this.deltaTracker = deltaTracker;
    }

    public GuiGraphics getGuiGraphics() {
        return guiGraphics;
    }

    public DeltaTracker getDeltaTracker() {
        return deltaTracker;
    }
}