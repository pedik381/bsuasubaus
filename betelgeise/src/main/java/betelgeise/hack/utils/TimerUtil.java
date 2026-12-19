package betelgeise.hack.utils;

public class TimerUtil {

    private long lastMS = System.currentTimeMillis();
    
    public static float clientSpeed = 1.0F;

    public static void setTimer(float speed) {
        clientSpeed = speed;
    }

    public static void resetTimer() {
        clientSpeed = 1.0F;
    }

    public boolean hasTimeElapsed(long time, boolean reset) {
        if (System.currentTimeMillis() - lastMS >= time) {
            if (reset) reset();
            return true;
        }
        return false;
    }

    public long getTime() {
        return System.currentTimeMillis() - lastMS;
    }

    public void reset() {
        lastMS = System.currentTimeMillis();
    }

    public void setTime(long time) {
        lastMS = time;
    }

    public static float getTimerspeed() {
        return clientSpeed;
    }
}