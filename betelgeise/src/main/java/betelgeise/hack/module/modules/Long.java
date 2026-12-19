package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.MovementUtils;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

public class Long extends Module {

    private int stage;
    private double moveSpeed;

    public Long() {
        super("Long Jump", Category.MOVE);
    }

    @Override
    public void onEnable() {
        stage = 0;
        moveSpeed = 0;
        super.onEnable();
    }
    
    @Override
    public void onDisable() {
        stage = 0;
        moveSpeed = 0;
        mc.level.tickRateManager().setTickRate(20.0F);
        super.onDisable();
    }

    @Subscribe
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;
        mc.level.tickRateManager().setTickRate(8.0F);

        // 1. Старт с земли
        if (mc.player.onGround() && MovementUtils.isMoving()) {
            mc.player.jumpFromGround();
            
            // Базовая скорость 1.21.4 + учет скорости от зелья
            moveSpeed = getBaseMoveSpeed() * 2.5; 
            stage = 1;
        } 
        // 2. Полет в воздухе
        else if (stage > 0 && !mc.player.onGround()) {
            if (stage == 1) {
                // Первый тик в воздухе — даем максимальный буст вперед
                MovementUtils.setSpeed(1.5); 
            } else if (stage == 2) {
                // Второй тик — удерживаем высокую скорость
                MovementUtils.setSpeed(2.5);
            } else {
                // Все последующие тики — плавно уменьшаем скорость (умножаем на коэффициент сохранения инерции)
                moveSpeed *= 0.994f; 
                
            }
            
            MovementUtils.setSpeed(moveSpeed);
            stage++;
        } 
        // 3. Приземление или остановка
        else {
            stage = 0;
            moveSpeed = 0;
        }
    }

    private double getBaseMoveSpeed() {
        double baseSpeed = 0.2873;
        if (mc.player.hasEffect(MobEffects.MOVEMENT_SPEED)) {
            int amplifier = mc.player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier();
            baseSpeed *= 1.0 + 0.2 * (amplifier + 1);
        }
        return baseSpeed;
    }
    
}