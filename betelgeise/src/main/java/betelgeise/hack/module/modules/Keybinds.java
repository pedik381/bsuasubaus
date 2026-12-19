package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.b;
import betelgeise.hack.clickGui.ClickGui;
import betelgeise.hack.event.EventRender2D;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.BlurUtil;
import betelgeise.hack.utils.DragUtil;
import betelgeise.hack.utils.GlowUtil;
import betelgeise.hack.utils.KeyUtil;
import betelgeise.hack.utils.MathUtil;
import betelgeise.hack.utils.RenderUtil;
import betelgeise.hack.utils.StencilUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;

import java.awt.Color;

public class Keybinds extends Module {

    public final DragUtil drag = new DragUtil(100, 100, 100, 22.5f);
    
    private float width, height;
    private float a;

    public Keybinds() {
        super("Keybinds", Category.VISUAL);
    }

    @Subscribe
    public void onRender2d(EventRender2D e) {
        if (mc.player == null) return;

        boolean hasBinds = false;
        for (Module f : b.instance.manager.modules) {
            if (f.enable && f.key != 0) {
                hasBinds = true;
                break;
            }
        }
        if (mc.screen instanceof ChatScreen) {
        	a = 1.0f;
        } else {
        a = MathUtil.lerp(a, hasBinds ? 1.0f : 0.0f, 10);
        }

        if (a <= 0.01f) {
            drag.height = 22.5f;
            return;
        }

        float speed = 16.0f; 
        float angle = (System.currentTimeMillis() % (int)(360 * speed)) / speed;
        Color[] themeColors = ClickGui.getCurrentTheme().getRotated(angle);
        
        Color[] colors = new Color[4];
        for (int i = 0; i < 4; i++) {
            colors[i] = new Color(themeColors[i].getRed(), themeColors[i].getGreen(), themeColors[i].getBlue(), (int) (themeColors[i].getAlpha() * a));
        }

        GuiGraphics guiGraphics = e.getGuiGraphics();

        width = MathUtil.lerp(width, 102, 10);
        height = MathUtil.lerp(height, drag.height, 10);

        float h = 22.5f;
        float yy = 0;
        PostProcessing p = (PostProcessing) b.instance.manager.getModule(PostProcessing.class);
        
        if(p.Blur.isEnabled()) {
        BlurUtil.drawBlur(drag.x, drag.y + 3, width, height - 5, p.br.getValue().floatValue() * a);
        }
        
        StencilUtil.initStencilToWrite();
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 0.5f, drag.y + 0.5f, width - 1, height - 1, 4, new Color(24, 24, 24, (int) (255 * a)));
        StencilUtil.readStencilBuffer(0);
        
        if(p.Glow.isEnabled()) {
        GlowUtil.drawGlowGradient2(guiGraphics, drag.x - 2, drag.y + 0.5f, width + 4, height - 1, p.gr.getValue().intValue(), colors[0], colors[1], colors[2], colors[3]);
        }
        RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x - 2.5f, drag.y + 0.5f, width + 5, height - 1, 5, colors[0], colors[1], colors[2], colors[3]);
        
        StencilUtil.readStencilBuffer(1);
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y, width, height, 4, new Color(255, 255, 255, (int) (30 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y, width, 22, 1.5f, new Color(0, 0, 0, (int) (255 * a)));
        
        RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x + 5.5f, drag.y + 5, 16, 12, 2, colors[0], colors[1], colors[2], colors[3]);
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 10.5f, drag.y + 13.5f, 6, 2.5f, 0, new Color(255, 255, 255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 8, drag.y + 7, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 12, drag.y + 7, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 16, drag.y + 7, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 8, drag.y + 10, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 12, drag.y + 10, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        RenderUtil.drawRoundedRect(guiGraphics, drag.x + 16, drag.y + 10, 3, 3, 0.5f, new Color(255, 255, 255, (int) (255 * a)));
        
        RenderUtil.drawRoundedRect(guiGraphics, drag.x, drag.y + height - 3, width, 10, 0, new Color(0, 0, 0, (int) (255 * a)));
        
        String title = "KEYBINDS";
        b.fontManager.BENZIN[2].drawString(guiGraphics, title, drag.x + 25.5f, drag.y + 3, new Color(255, 255, 255, (int) (255 * a)).getRGB(), 10f);

        for (Module f : b.instance.manager.modules) {
            boolean shouldShow = f.enable && f.key != 0;
            f.animAlpha = MathUtil.lerp(f.animAlpha, shouldShow ? 1.0f : 0.0f, 10);

            if (f.animAlpha <= 0.05f) continue;

            int alphaValue = (int) (255 * f.animAlpha * a);
            alphaValue = Math.max(0, Math.min(255, alphaValue));

            String textName = f.name;
            b.fontManager.BENZIN[2].drawString(guiGraphics, textName, drag.x + 4, drag.y + 21.5f + yy, new Color(255, 255, 255, alphaValue).getRGB(), 8f);

            String textKey = KeyUtil.getKey(f.key);
            float wKey = b.fontManager.BENZIN[2].getStringWidth(textKey, 8f);
            b.fontManager.BENZIN[2].drawString(guiGraphics, textKey, drag.x + 100 - 4 - wKey, drag.y + 21.5f + yy, new Color(255, 255, 255, alphaValue).getRGB(), 8f);

            h += 14 * f.animAlpha;
            yy += 14 * f.animAlpha;
        }

        StencilUtil.uninitStencilBuffer();

        drag.width = 100;
        drag.height = h;
    }
}