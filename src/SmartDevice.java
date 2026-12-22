public abstract class SmartDevice implements Controllable {
    protected String deviceId;
    protected String name;
    protected boolean powerStatus;

    public SmartDevice(String deviceId, String name) {
        this.deviceId = deviceId;
        this.name = name;
        this.powerStatus = false;
    }

    @Override
    public void turnOn() {
        this.powerStatus = true;
        System.out.println("[" + getDeviceType() + "] " + name + " turned ON.");
    }

    @Override
    public void turnOff() {
        this.powerStatus = false;
        System.out.println("[" + getDeviceType() + "] " + name + " turned OFF.");
    }

    public void turnOnSilent() {
        this.powerStatus = true;
    }

    public void turnOffSilent() {
        this.powerStatus = false;
    }

    @Override
    public boolean isOn() {
        return powerStatus;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getName() {
        return name;
    }

    public abstract String getDeviceType();
    public abstract String getStatus();
    public abstract void applyRoutine(String routineName);
}