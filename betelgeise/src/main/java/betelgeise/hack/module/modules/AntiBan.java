package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.b;
import betelgeise.hack.event.EventTick;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.User;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AntiBan extends Module {

    private boolean isReconnecting = false;
    private int ticksDelay = 0;
    private ServerData lastServerData = null;
    private String baseNick = null;

    private final List<String> connectCommands = new ArrayList<>();
    private final List<String> disconnectCommands = new ArrayList<>();
    private int currentVpnIndex = 0;

    public AntiBan() {
        super("AntiBan", Category.PLAYER);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        initVpnFiles();
    }

    @Subscribe
    public void onTick(EventTick event) { 
        if (!enable) return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.getCurrentServer() != null) {
            lastServerData = mc.getCurrentServer();
        }

        if (mc.getUser() != null && baseNick == null) {
            String currentName = mc.getUser().getName();
            baseNick = currentName.contains("_") ? currentName.split("_")[0] : currentName;
        }

        if (mc.screen instanceof DisconnectedScreen && !isReconnecting) {
            System.out.println("[" + b.NAME + "] Disconnect detected! Changing data...");
            
            changeNick(mc);
            switchVpn();
            
            isReconnecting = true;
            ticksDelay = 160; 
        }

        if (isReconnecting) {
            ticksDelay--;
            if (ticksDelay <= 0) {
                isReconnecting = false;
                reconnect(mc);
            }
        }
    }

    private void changeNick(Minecraft mc) {
        String currentBase = (baseNick != null) ? baseNick : "Betel";
        String newNick = currentBase + "_" + (int)(Math.random() * 90000 + 10000);
        try {
            Field userField = Minecraft.class.getDeclaredField("user"); 
            userField.setAccessible(true);
            
            User newSession = new User(newNick, UUID.randomUUID(), "", Optional.empty(), Optional.empty(), User.Type.MOJANG);
            userField.set(mc, newSession);
            
            System.out.println("[" + b.NAME + "] Nick changed to: " + newNick);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void switchVpn() {
        if (connectCommands.isEmpty()) {
            System.out.println("[" + b.NAME + "] No external VPN configurations found!");
            return;
        }

        Thread vpnThread = new Thread(() -> {
            try {
                if (currentVpnIndex < disconnectCommands.size()) {
                    String discCmd = disconnectCommands.get(currentVpnIndex);
                    if (!discCmd.isEmpty()) {
                        Runtime.getRuntime().exec(discCmd).waitFor();
                    }
                }

                currentVpnIndex = (currentVpnIndex + 1) % connectCommands.size();

                String connCmd = connectCommands.get(currentVpnIndex);
                if (!connCmd.isEmpty()) {
                    Runtime.getRuntime().exec(connCmd);
                }
                
                System.out.println("[" + b.NAME + "] Switched to VPN profile index: " + currentVpnIndex);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        vpnThread.start();
    }

    private void initVpnFiles() {
        try {
            File baseDir = new File(Minecraft.getInstance().gameDirectory, b.NAME);
            File vpnsDir = new File(baseDir, "vpns");
            if (!vpnsDir.exists()) {
                vpnsDir.mkdirs();
            }

            File wsFile = new File(vpnsDir, "windscribe.txt");
            if (!wsFile.exists()) {
                FileWriter writer = new FileWriter(wsFile);
                writer.write("CONNECT: \"C:\\Program Files\\Windscribe\\windscribe-cli.exe\" connect\n");
                writer.write("DISCONNECT: \"C:\\Program Files\\Windscribe\\windscribe-cli.exe\" disconnect\n");
                writer.close();
            }

            connectCommands.clear();
            disconnectCommands.clear();

            File[] files = vpnsDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().endsWith(".txt")) {
                        BufferedReader reader = new BufferedReader(new FileReader(file));
                        String line;
                        String conn = "";
                        String disc = "";
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("CONNECT:")) {
                                conn = line.substring(8).trim();
                            } else if (line.startsWith("DISCONNECT:")) {
                                disc = line.substring(11).trim();
                            }
                        }
                        reader.close();
                        if (!conn.isEmpty()) {
                            connectCommands.add(conn);
                            disconnectCommands.add(disc);
                        }
                    }
                }
            }
            System.out.println("[" + b.NAME + "] Loaded " + connectCommands.size() + " VPN files from /vpns/");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void reconnect(Minecraft mc) {
        if (lastServerData != null) {
            System.out.println("[" + b.NAME + "] Reconnecting to " + lastServerData.ip);
            ServerAddress serverAddress = ServerAddress.parseString(lastServerData.ip);
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, lastServerData, false, null);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        isReconnecting = false;
        baseNick = null;
    }
}