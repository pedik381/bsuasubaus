package betelgeise.hack.utils;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.Tesselator;

import net.minecraft.client.Minecraft;

public interface IMinecraft {

    Minecraft mc = Minecraft.getInstance();
    Window sr = Minecraft.getInstance().getWindow();
    Tesselator tesselator = Tesselator.getInstance();
}