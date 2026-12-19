package betelgeise.hack.module.modules;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import com.google.common.eventbus.Subscribe;
import betelgeise.hack.b;
import betelgeise.hack.clickGui.ClickGui;
import betelgeise.hack.event.EventRender2D;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.utils.BlurUtil;
import betelgeise.hack.utils.DragUtil;
import betelgeise.hack.utils.RenderUtil;
import betelgeise.hack.utils.StencilUtil;
import betelgeise.hack.utils.GlowUtil;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.opengl.GL11;

public class ModuleList extends Module {

    public final DragUtil drag = new DragUtil(4, 5, 100, 14);
    
    public final ModeSetting mode = new ModeSetting("Rect", "Rect1", "Outline");

    public ModuleList() {
        super("Module List", Category.VISUAL);
        addSettings(mode);
    }

    @Subscribe
    public void onRender2D(EventRender2D e) {
        GuiGraphics guiGraphics = e.getGuiGraphics();

        ArrayList<Module> activeModules = new ArrayList<>();
        for (Module m : b.instance.manager.modules) { 
            if (m.enable && !m.name.equalsIgnoreCase("Module List") && !m.name.equalsIgnoreCase("ArrayList")) {
                activeModules.add(m);
            }
        }

        activeModules.sort(new Comparator<Module>() {
            @Override
            public int compare(Module m1, Module m2) {
                float width1 = b.fontManager.BENZIN[2].getStringWidth(m1.name, 12f);
                float width2 = b.fontManager.BENZIN[2].getStringWidth(m2.name, 12f);
                return Float.compare(width2, width1);
            }
        });

        if (activeModules.isEmpty()) {
            drag.width = 50;
            drag.height = 14;
            return;
        }

        float maxWidth = 0;
        for (Module m : activeModules) {
            float width = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
            if (width > maxWidth) {
                maxWidth = width;
            }
        }
        
        drag.width = maxWidth + 8;
        drag.height = activeModules.size() * 14;

        int screenWidth = e.getGuiGraphics().guiWidth();
        boolean isLeft = (drag.x + drag.width / 2f) < (screenWidth / 2f);

        PostProcessing p = (PostProcessing) b.instance.manager.getModule(PostProcessing.class);

        ClickGui.Theme currentTheme = ClickGui.getCurrentTheme();
        Color colorA = currentTheme.c1;
        Color colorB = currentTheme.c2;

        if (p.Glow.isEnabled()) {
            int glowRadius = p.gr.getValue().intValue();
            
            StencilUtil.initStencilToWrite();
            float yOffsetGlowMask = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                RenderUtil.drawRoundedRect(guiGraphics, xPos - 4, yOffsetGlowMask - 0.5f, textWidth + 10, 14, 0, new Color(255, 255, 255, 255));
                yOffsetGlowMask += 14;
            }
            
            GL11.glColorMask(true, true, true, true);
            GL11.glStencilFunc(GL11.GL_NOTEQUAL, 1, 1);
            GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            
            float yOffsetGlowDraw = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                
                double offsetTime = System.currentTimeMillis() * 0.003 - (i * 0.25);
                float factor = (float) (Math.sin(offsetTime) * 0.5 + 0.5);
                
                int rGlow = (int) (colorA.getRed() + (colorB.getRed() - colorA.getRed()) * factor);
                int gGlow = (int) (colorA.getGreen() + (colorB.getGreen() - colorA.getGreen()) * factor);
                int bGlow = (int) (colorA.getBlue() + (colorB.getBlue() - colorA.getBlue()) * factor);
                Color stepGlowColor = new Color(rGlow, gGlow, bGlow, 255);
                
                GlowUtil.drawGlow(guiGraphics, xPos - 4, yOffsetGlowDraw - 1, textWidth + 10, 15, glowRadius, stepGlowColor.getRGB());
                yOffsetGlowDraw += 14;
            }
            StencilUtil.uninitStencilBuffer();
        }

        if (p.Blur.isEnabled()) {
            float yOffsetBlur = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                BlurUtil.drawBlur(xPos - 4, yOffsetBlur, textWidth + 10, 14, p.br.getValue().floatValue());
                yOffsetBlur += 14;
            }
        }
        
        if(mode.is("Rect1")) {
            StencilUtil.initStencilToWrite();
            float yOffsetGlowMask = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                RenderUtil.drawRoundedRect(guiGraphics, xPos - 4, yOffsetGlowMask - 0.5f, textWidth + 10, 14, 0, new Color(255, 255, 255, 255));
                yOffsetGlowMask += 14;
            }
            
            GL11.glColorMask(true, true, true, true);
            GL11.glStencilFunc(GL11.GL_NOTEQUAL, 1, 1);
            GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            
            float yOffset1 = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                
                double offsetTime = System.currentTimeMillis() * 0.003 - (i * 0.25);
                float factor = (float) (Math.sin(offsetTime) * 0.5 + 0.5);
                
                int r = (int) (colorA.getRed() + (colorB.getRed() - colorA.getRed()) * factor);
                int g = (int) (colorA.getGreen() + (colorB.getGreen() - colorA.getGreen()) * factor);
                int bCurr = (int) (colorA.getBlue() + (colorB.getBlue() - colorA.getBlue()) * factor);
                Color stepColor = new Color(r, g, bCurr, 255);
                
                RenderUtil.drawRoundedRect(guiGraphics, xPos - 7, yOffset1 - 1, textWidth + 16, 15, 3, stepColor);
                yOffset1 += 14;
            }
            StencilUtil.uninitStencilBuffer();
        }
        
        if(mode.is("Outline")) {
            StencilUtil.initStencilToWrite();
            float yOffsetGlowMask = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                RenderUtil.drawRoundedRect(guiGraphics, xPos - 4, yOffsetGlowMask - 0.5f, textWidth + 10, 14, 0, new Color(255, 255, 255, 255));
                yOffsetGlowMask += 14;
            }
            
            GL11.glColorMask(true, true, true, true);
            GL11.glStencilFunc(GL11.GL_NOTEQUAL, 1, 1);
            GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
            
            float yOffset1 = drag.y;
            for (int i = 0; i < activeModules.size(); i++) {
                Module m = activeModules.get(i);
                float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
                float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
                
                double offsetTime = System.currentTimeMillis() * 0.003 - (i * 0.25);
                float factor = (float) (Math.sin(offsetTime) * 0.5 + 0.5);
                
                int r = (int) (colorA.getRed() + (colorB.getRed() - colorA.getRed()) * factor);
                int g = (int) (colorA.getGreen() + (colorB.getGreen() - colorA.getGreen()) * factor);
                int bCurr = (int) (colorA.getBlue() + (colorB.getBlue() - colorA.getBlue()) * factor);
                Color stepColor = new Color(r, g, bCurr, 255);
                
                RenderUtil.drawRoundedRect(guiGraphics, xPos - 6.5f, yOffset1 - 2.5f, textWidth + 15, 18, 0, stepColor);
                yOffset1 += 14;
            }
            StencilUtil.uninitStencilBuffer();
        }

        StencilUtil.initStencilToWrite();
        float yOffsetMask = drag.y;
        for (int i = 0; i < activeModules.size(); i++) {
            Module m = activeModules.get(i);
            float textWidth = b.fontManager.BENZIN[2].getStringWidth(m.name, 12f);
            float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;
            RenderUtil.drawRoundedRect(guiGraphics, xPos - 4, yOffsetMask - 1, textWidth + 10, 15, 0, new Color(255, 255, 255, 255));
            yOffsetMask += 14;
        }
        StencilUtil.readStencilBuffer(1);
        RenderUtil.drawRoundedRect(guiGraphics, drag.x - 20, drag.y - 10, drag.width + 40, drag.height + 20, 0, new Color(255, 255, 255, 30));
        StencilUtil.uninitStencilBuffer();

        float yOffset = drag.y; 
        for (int i = 0; i < activeModules.size(); i++) {
            Module m = activeModules.get(i);
            String name = m.name;
            
            float textWidth = b.fontManager.BENZIN[2].getStringWidth(name, 12f);
            float xPos = isLeft ? drag.x + 4 : (drag.x + drag.width) - textWidth - 4;

            double offsetTime = System.currentTimeMillis() * 0.003 - (i * 0.25);
            float factor = (float) (Math.sin(offsetTime) * 0.5 + 0.5);
            
            int r = (int) (colorA.getRed() + (colorB.getRed() - colorA.getRed()) * factor);
            int g = (int) (colorA.getGreen() + (colorB.getGreen() - colorA.getGreen()) * factor);
            int bCurr = (int) (colorA.getBlue() + (colorB.getBlue() - colorA.getBlue()) * factor);
            Color stepColor = new Color(r, g, bCurr, 255);
            
            b.fontManager.BENZIN[2].drawString(guiGraphics, name, xPos - 1, yOffset - 4, stepColor.getRGB(), 12f);

            yOffset += 14; 
        }
    }
}