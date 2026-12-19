package betelgeise.hack.utils.font.api;

import betelgeise.hack.utils.RenderUtil;
import betelgeise.hack.utils.font.api.msdf.MsdfFont;
import net.minecraft.client.gui.GuiGraphics;

public class Font {
    private MsdfFont font;
    private float size;

    public Font(MsdfFont font) {
        this.font = font;
    }

    private Font(MsdfFont font, float size) {
        this(font);
        this.size = size;
    }

    public Font withSize(float size) {
        return new Font(this.font, size / 2.f);
    }

    public void drawString(GuiGraphics guiGraphics, float spacing, String text, float x, float y, int color) {
        RenderUtil.Font.drawString(guiGraphics, font, size, spacing, text, x, y, color);
    }

    public void drawString(GuiGraphics guiGraphics, String text, float x, float y, int color) {
        RenderUtil.Font.drawString(guiGraphics, font, size, 0, text, x, y, color);
    }

    public void drawStringWithDefaultRender(GuiGraphics guiGraphics, float spacing, String text, float x, float y, int color) {
        RenderUtil.Font.drawStringWithDefaultRender(guiGraphics, font, size, spacing, text, x, y, color);
    }

    public void drawStringWithDefaultRender(GuiGraphics guiGraphics, String text, float x, float y, int color) {
        RenderUtil.Font.drawStringWithDefaultRender(guiGraphics, font, size, 0, text, x, y, color);
    }

    public void drawString(GuiGraphics guiGraphics, String text, float x, float y, int color, float size) {
        RenderUtil.Font.drawString(guiGraphics, font, size, 0, text, x, y, color);
    }

    public void drawString(GuiGraphics guiGraphics, float spacing, String text, float x, float y, int color, float size) {
        RenderUtil.Font.drawString(guiGraphics, font, size, spacing, text, x, y, color);
    }

    public void drawStringWithDefaultRender(GuiGraphics guiGraphics, String text, float x, float y, int color, float size) {
        RenderUtil.Font.drawStringWithDefaultRender(guiGraphics, font, size, 0, text, x, y, color);
    }

    public void drawStringWithDefaultRender(GuiGraphics guiGraphics, float spacing, String text, float x, float y, int color, float size) {
        RenderUtil.Font.drawStringWithDefaultRender(guiGraphics, font, size, spacing, text, x, y, color);
    }
    
    public void draw(GuiGraphics guiGraphics, String text, float x, float y, float size, int color) {
        drawString(guiGraphics, text, x, y, color, size);
    }

    public float getStringWidth(String text) {
        return font.getWidth(text, this.size);
    }

    public float getStringWidth(String text, float size) {
        return font.getWidth(text, size);
    }

    public MsdfFont getFont() {
        return font;
    }
}