package betelgeise.hack.module.modules;

import java.awt.Color;
import com.google.common.eventbus.Subscribe;
import betelgeise.hack.b;
import betelgeise.hack.clickGui.ClickGui;
import betelgeise.hack.event.EventRender2D;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.BlurUtil;
import betelgeise.hack.utils.RenderUtil;
import betelgeise.hack.utils.StencilUtil;
import betelgeise.hack.utils.DragUtil;
import betelgeise.hack.utils.GlowUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class watermark extends Module {

    public final DragUtil drag = new DragUtil(12, 6.5f, 150, 28);

    public watermark() {
        super("Watermark", Category.VISUAL);
    }

    @Subscribe
    public void onRender2D(EventRender2D e) {
         GuiGraphics guiGraphics = e.getGuiGraphics();
         float speed = 16.0f; 
         float angle = (System.currentTimeMillis() % (int)(360 * speed)) / speed;
         Color[] colors = ClickGui.getCurrentTheme().getRotated(angle);
         
         int width = (int) b.fontManager.BENZIN[2].getStringWidth("BETELGEISE | FPS: " + mc.getFps(), 14f);
         drag.width = width + 45; 

         float localX = drag.x - 12;
         float localY = drag.y - 6.5f;
         PostProcessing p = (PostProcessing) b.instance.manager.getModule(PostProcessing.class);
         if(p.Blur.isEnabled()) {
         BlurUtil.drawBlur(drag.x, drag.y + 0.5f, drag.width, 28, p.br.getValue().floatValue());
         }
         StencilUtil.initStencilToWrite();
         RenderUtil.drawRect(guiGraphics, drag.x, drag.y, drag.width, 28, new Color(0,0,0, 100));
         StencilUtil.readStencilBuffer(0);
         
         if(p.Glow.isEnabled()) {
         GlowUtil.drawGlowGradient2(guiGraphics, drag.x - 7, drag.y - 0.5f, drag.width + 14, 29, p.gr.getValue().intValue(), colors[0], colors[1], colors[2], colors[3]);
         }
         RenderUtil.drawRoundedGradientRect(guiGraphics, drag.x - 7, drag.y - 0.5f, drag.width + 14, 29, 8, colors[0], colors[1], colors[2], colors[3]);
         StencilUtil.uninitStencilBuffer();
         
         RenderUtil.drawRect(guiGraphics, drag.x, drag.y, drag.width, 28, new Color(30,30,30, 100));
         
         RenderUtil.drawRoundedRect(guiGraphics, 17 + localX, 10.5f + localY, 146, 20, 8, new Color(255, 255, 255, 50));
         RenderUtil.drawRoundedGradientRect(guiGraphics, 17 + localX, 10.5f + localY, 23, 20, 8, colors[0], colors[1], colors[2], colors[3]);
         
         float fpsWidth = b.fontManager.BENZIN[2].getStringWidth("" + mc.getFps(), 14f) + 10;
         RenderUtil.drawRoundedRect(guiGraphics, 216.5f + localX, 10.5f + localY, fpsWidth, 20, 8, new Color(255, 255, 255, 50));
         
         b.fontManager.BENZIN[2].drawString(guiGraphics, "BETELGEISE | FPS: " + mc.getFps(), 40 + localX, 9 + localY, -1, 14f);
         RenderUtil.drawImage(guiGraphics, new ResourceLocation("minecraft", "betelgeise/image/star.png"), 18.5f + localX, 10 + localY, 20, 20, new Color(255, 255, 255, 250));
    }
}