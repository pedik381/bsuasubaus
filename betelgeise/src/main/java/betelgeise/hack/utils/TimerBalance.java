package betelgeise.hack.utils;

public class TimerBalance {
    private static long balance = 0;
    private static long lastTime = System.nanoTime();

    public static void update() {
        long currentTime = System.nanoTime();
        long deltaTime = currentTime - lastTime;
        lastTime = currentTime;
        balance += 50000000L - deltaTime;

        if (balance > 2500000000L) {
            balance = 2500000000L;
        }
        if (balance < -1000000000L) {
            balance = -1000000000L;
        }
    }

    public static long getBalance() {
        return balance;
    }

    public static void setBalance(long value) {
        balance = value;
    }
    
    public static void reset() {
        balance = 0;
        lastTime = System.nanoTime();
    }
}