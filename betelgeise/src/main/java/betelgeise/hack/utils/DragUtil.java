package betelgeise.hack.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;

public class DragUtil {
    public float x, y;
    public float width, height;
    private boolean dragging;
    private float startX, startY;

    public DragUtil(float defaultX, float defaultY, float width, float height) {
        this.x = defaultX;
        this.y = defaultY;
        this.width = width;
        this.height = height;
        DragManager.getDrags().add(this);
    }

    private boolean isChatOpen() {
        return Minecraft.getInstance().screen instanceof ChatScreen;
    }

    public void update(double mouseX, double mouseY) {
        if (!isChatOpen()) {
            dragging = false;
            return;
        }

        if (dragging) {
            this.x = (float) (mouseX - startX);
            this.y = (float) (mouseY - startY);

            int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            if (this.x < 0) this.x = 0;
            if (this.y < 0) this.y = 0;
            if (this.x + this.width > screenWidth) this.x = screenWidth - this.width;
            if (this.y + this.height > screenHeight) this.y = screenHeight - this.height;
        }
    }

    public boolean onClick(double mouseX, double mouseY, int button) {
        if (isChatOpen() && button == 0 && isHovered(mouseX, mouseY)) {
            this.dragging = true;
            this.startX = (float) (mouseX - this.x);
            this.startY = (float) (mouseY - this.y);
            return true;
        }
        return false;
    }

    public void onRelease(int button) {
        if (button == 0) {
            this.dragging = false;
        }
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
    }
}