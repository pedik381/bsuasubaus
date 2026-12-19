package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.event.PacketReceiveEvent;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.ModeSetting;
import betelgeise.hack.settings.impl.NumberSetting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

public class Velocity extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Packet", "Packet", "Matrix");
    private final NumberSetting horizontal = new NumberSetting("Horizontal", 0, 100, 0, 1);
    private final NumberSetting vertical = new NumberSetting("Vertical", 0, 100, 0, 1);
    private final NumberSetting chance = new NumberSetting("Chance", 100, 100, 0, 1);
    private final BooleanSetting onlyWhileMoving = new BooleanSetting("Only while moving", false);
    private final BooleanSetting dodgeArrows = new BooleanSetting("DodgeArrows", true);

    public Velocity() {
        super("Velocity", Category.FIGHT);
        addSettings(mode, horizontal, vertical, chance, onlyWhileMoving, dodgeArrows);
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent e) {
        if (mc.player == null) return;

        if (onlyWhileMoving.isEnabled() && (mc.player.xxa == 0 && mc.player.zza == 0)) return;
        if (chance.getValue() != 100 && ThreadLocalRandom.current().nextDouble(0, 100) > chance.getValue()) return;

        Packet<?> packet = e.getPacket();

        switch (mode.getMode()) {
            case "Packet":
                if (packet instanceof ClientboundSetEntityMotionPacket s12) {
                    if (s12.getId() == mc.player.getId()) {
                        if (cancel(e)) return;

                        double x = (s12.getXa() / 8000.0) * (horizontal.getValue() / 100.0);
                        double y = (s12.getYa() / 8000.0) * (vertical.getValue() / 100.0);
                        double z = (s12.getZa() / 8000.0) * (horizontal.getValue() / 100.0);

                        e.setCancelled(true);
                        mc.player.setDeltaMovement(x, y, z);
                    }
                } else if (packet instanceof ClientboundExplodePacket s27) {
                    if (cancel(e)) return;

                    if (s27.playerKnockback().isPresent()) {
                        Vec3 knockback = s27.playerKnockback().get();
                        double x = knockback.x * (horizontal.getValue() / 100.0);
                        double y = knockback.y * (vertical.getValue() / 100.0);
                        double z = knockback.z * (horizontal.getValue() / 100.0);

                        e.setCancelled(true);
                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(x, y, z));
                    }
                }
                break;

            case "Matrix":
                if (packet instanceof ClientboundSetEntityMotionPacket s12) {
                    if (s12.getId() == mc.player.getId()) {
                        double x = (s12.getXa() / 8000.0) * 0.05;
                        double y = (s12.getYa() / 8000.0);
                        double z = (s12.getZa() / 8000.0) * 0.05;

                        e.setCancelled(true);
                        mc.player.setDeltaMovement(x, y, z);
                    }
                }
                break;
        }
    }

    @Subscribe
    public void onMotion(EventMotion e) {
        if (!dodgeArrows.isEnabled()) return;
        if (mc.player == null || mc.level == null) return;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof AbstractArrow arrow)) continue;

            double x = arrow.getX();
            double y = arrow.getY();
            double z = arrow.getZ();

            double mx = arrow.getDeltaMovement().x;
            double my = arrow.getDeltaMovement().y;
            double mz = arrow.getDeltaMovement().z;

            for (int i = 0; i < 60; i++) {
                x += mx;
                y += my;
                z += mz;

                mx *= 0.99;
                my *= 0.99;
                mz *= 0.99;

                my -= 0.05;

                double dx = x - mc.player.getX();
                double dy = y - (mc.player.getY() + 1.5);
                double dz = z - mc.player.getZ();

                if (dx * dx + dy * dy + dz * dz < 1.4) {
                    dodge();
                    return;
                }
            }
        }
    }

    private void dodge() {
        double yaw = Math.toRadians(mc.player.getYRot());

        double[][] dirs = {
                {-Math.sin(yaw + Math.PI / 2), Math.cos(yaw + Math.PI / 2)},
                {-Math.sin(yaw - Math.PI / 2), Math.cos(yaw - Math.PI / 2)},
                {-Math.sin(yaw + Math.PI), Math.cos(yaw + Math.PI)}
        };

        double speed = Math.sqrt(mc.player.getDeltaMovement().x * mc.player.getDeltaMovement().x + mc.player.getDeltaMovement().z * mc.player.getDeltaMovement().z);
        if (speed < 0.1) speed = 0.1;

        double bestX = 0;
        double bestZ = 0;
        double bestScore = -999;

        for (double[] d : dirs) {
            double x = d[0];
            double z = d[1];

            if (!isSafe(x, z)) continue;

            double score = distanceFromArrows(mc.player.getX() + x, mc.player.getZ() + z);

            if (score > bestScore) {
                bestScore = score;
                bestX = x;
                bestZ = z;
            }
        }

        if (bestScore > -999) {
            mc.player.setDeltaMovement(bestX * speed, mc.player.getDeltaMovement().y, bestZ * speed);
        }
    }

    private double distanceFromArrows(double x, double z) {
        double best = 0;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof AbstractArrow)) continue;

            double dx = entity.getX() - x;
            double dz = entity.getZ() - z;

            double dist = Math.sqrt(dx * dx + dz * dz);

            if (dist > best) best = dist;
        }

        return best;
    }

    private boolean isSafe(double x, double z) {
        BlockPos pos = BlockPos.containing(mc.player.getX() + x, mc.player.getY(), mc.player.getZ() + z);
        BlockPos below = pos.below();

        BlockState state = mc.level.getBlockState(pos);
        BlockState stateBelow = mc.level.getBlockState(below);

        return state.isAir() && !stateBelow.isAir();
    }

    private boolean cancel(PacketReceiveEvent e) {
        if (horizontal.getValue() == 0 && vertical.getValue() == 0) {
            e.setCancelled(true);
            return true;
        }
        return false;
    }
}