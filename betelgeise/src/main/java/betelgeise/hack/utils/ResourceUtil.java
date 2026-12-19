package betelgeise.hack.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

public class ResourceUtil implements IMinecraft, IGson {
    public static List<IoSupplier<InputStream>> getIcons(String namespace) {
        return List.of(
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_16x16.png")),
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_32x32.png")),
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_48x48.png")),
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_128x128.png")),
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_256x256.png")),
                () -> mc.getResourceManager().open(ResourceLocation.withDefaultNamespace(namespace + "/icons/icon_512x512.png"))
        );
    }

    public static JsonObject toJson(ResourceLocation identifier) {
        return JsonParser.parseString(toString(identifier)).getAsJsonObject();
    }

    public static <T> T fromJsonToInstance(ResourceLocation identifier, Class<T> clazz) {
        return gson.fromJson(toString(identifier), clazz);
    }

    public static String toString(ResourceLocation identifier) {
        return toString(identifier, "\n");
    }

    public static String toString(ResourceLocation identifier, String delimiter) {
        try (InputStream inputStream = mc.getResourceManager().open(identifier);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines().collect(Collectors.joining(delimiter));
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}