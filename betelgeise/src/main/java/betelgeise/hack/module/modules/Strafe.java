package betelgeise.hack.module.modules;

import com.google.common.eventbus.Subscribe;
import betelgeise.hack.event.EventMotion;
import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.utils.MovementUtils;
import betelgeise.hack.utils.a;
import net.minecraft.core.BlockPos;

public final class Strafe extends Module {

	public static double oldSpeed, contextFriction;
	public static boolean needSwap, prevSprint;
	public static int counter, noSlowTicks;

	public Strafe() {
		super("Strafe", Category.MOVE);
	}

	@Override
	public void onEnable() {
		super.onEnable();
		oldSpeed = 0.0;
		contextFriction = 0.0;
		counter = 0;
		noSlowTicks = 0;
		needSwap = false;
		prevSprint = false;
	}

	@Subscribe
	public void onMotion(EventMotion e) {
		if (mc.player == null || mc.level == null) return;
		
		// Проверяем, зажаты ли клавиши движения (WASD). 
		// Если игрок ничего не жмет, стрейф не должен принудительно двигать его тело.
		boolean isPressingKeys = mc.player.input.leftImpulse != 0.0F || mc.player.input.forwardImpulse != 0.0F;
		
		if (!isPressingKeys) {
			oldSpeed = 0.0;
			return;
		}

		// Замена жесткого 0.15f в воздухе. Корректируем скорость только при реальной смене направления.
		if (!mc.player.onGround()) {
			double currentSpeed = MovementUtils.getSpeed();
			// Ограничиваем максимальный стрейф в воздухе легитным лимитом (около 0.26 норм для ванилы)
			if (currentSpeed > 0.26) {
				MovementUtils.setSpeed((float) Math.max(currentSpeed - 0.002, 0.26));
			} else {
				MovementUtils.setSpeed(0.26f); // Безопасный лимит скорости в воздухе для большинства античитов
			}
		}

		// Убираем жесткий verticalCollision буст, так как он мгновенно банится за Fly/Step.
		// Вместо этого даем прыгнуть только если игрок на земле и зажал пробел (или автопрыжок)
		if (mc.player.onGround() && mc.options.keyJump.isDown()) {
			// Обычный легитный прыжок
			mc.player.jumpFromGround(); 
		}

		if (MovementUtils.isMoving() && !mc.player.onGround()) {
			boolean fromGround = mc.player.onGround();
			boolean toGround = mc.player.onGround(); 
			boolean jump = mc.player.getDeltaMovement().y > 0;
			
			float speedAttributes = getAIMoveSpeed();
			final float frictionFactor = getFrictionFactor();
			float n6 = 0.91f;
			if (fromGround) {
				n6 = frictionFactor;
			}
			final float n7 = 0.16277136f / (n6 * n6 * n6);
			float n8;
			if (fromGround) {
				n8 = speedAttributes * n7;
				if (jump) {
					// Снизили буст при прыжке с 0.2 до 0.15, чтобы не триггерить проверку "Speed A"
					n8 += 0.15f; 
				}
			} else {
				// В воздухе используем стандартное ванильное ускорение
				n8 = 0.02f; 
			}
			
			boolean noslow = false;
			double max2 = oldSpeed + n8;
			double max = 0.0;
			
			if (mc.player.isUsingItem() && !jump) {
				double n10 = oldSpeed + n8 * 0.5 + 0.004999999888241291;
				double motionY2 = mc.player.getDeltaMovement().y;
				if (motionY2 != 0.0 && Math.abs(motionY2) < 0.08) {
					n10 += 0.055;
				}
				if (max2 > (max = Math.max(0.043, n10))) {
					noslow = true;
					++noSlowTicks;
				} else {
					noSlowTicks = Math.max(noSlowTicks - 1, 0);
				}
			} else {
				noSlowTicks = 0;
			}
			
			if (noSlowTicks > 3) {
				max2 = max - 0.019;
			} else {
				// 0.22 - стандартная скорость ходьбы, опускаем планку, чтобы не было "дерганий" на месте
				max2 = Math.max(noslow ? 0 : 0.22, max2) - (counter++ % 2 == 0 ? 0.001 : 0.0015);
			}
			
			contextFriction = n6;
			if (!toGround && !fromGround) {
				needSwap = true;
			} else {
				prevSprint = false;
			}
			
			MovementUtils.setSpeed(max2);
			oldSpeed = MovementUtils.getSpeed() * contextFriction;
		} else {
			oldSpeed = 0.0;
		}
	}

	public float getAIMoveSpeed() {
		boolean prevSprinting = mc.player.isSprinting();
		mc.player.setSprinting(false);
		// Множитель 1.3f часто вызывает детекты на серверах с жестким NoCheatPlus/Grim.
		// Безопасное значение — 1.2f или динамический расчет.
		float speed = mc.player.getSpeed() * 1.11f; 
		mc.player.setSprinting(prevSprinting);
		return speed;
	}

	private float getFrictionFactor() {
		BlockPos blockPos = new BlockPos((int) mc.player.getX(), (int) (mc.player.getBoundingBox().minY - 0.5D), (int) mc.player.getZ());
		return mc.level.getBlockState(blockPos).getBlock().getFriction() * 0.91F;
	}
}