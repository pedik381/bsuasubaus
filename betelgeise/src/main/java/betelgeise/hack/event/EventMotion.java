package betelgeise.hack.event;

public class EventMotion extends Event {
    
    public static EventMotion CURRENT;
    private double x;
    private double y;
    private double z;
    public float yaw;
    public float pitch;
    private float yaw2;
    private float pitch2;
    private boolean rotationsModified = false; 
    private boolean onGround;
    private boolean alwaysSend;

    public EventMotion(Event.Type type, double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.setType(type);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.yaw2 = yaw;
        this.pitch2 = pitch;
        this.onGround = onGround;
        this.alwaysSend = false;
    }
    
    public float getYaw2() {
        return this.yaw2;
    }

    public void setYaw2(float yaw2) {
        this.yaw2 = yaw2;
        this.rotationsModified = true;
    }

    public float getPitch2() {
        return this.pitch2;
    }

    public void setPitch2(float pitch2) {
        this.pitch2 = pitch2;
        this.rotationsModified = true;
    }

    public boolean areRotationsModified() {
        return this.rotationsModified;
    }

    public double getX() {
        return this.x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return this.y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return this.z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isAlwaysSend() {
        return this.alwaysSend;
    }

    public void setAlwaysSend(boolean alwaysSend) {
        this.alwaysSend = alwaysSend;
    }
}