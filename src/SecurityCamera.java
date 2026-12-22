public class SecurityCamera extends SmartDevice {
    private boolean isRecording;
    private boolean nightVisionEnabled;

    public SecurityCamera(String deviceId, String name) {
        super(deviceId, name);
        this.isRecording = false;
        this.nightVisionEnabled = true;
    }

    public boolean isRecording() {
        return isRecording;
    }

    public boolean isNightVisionEnabled() {
        return nightVisionEnabled;
    }

    public void setRecording(boolean recording) {
        this.isRecording = recording;
        System.out.println("[SecurityCamera] " + name + " recording state: " + (recording ? "ACTIVE" : "PAUSED"));
    }

    public void setNightVisionEnabled(boolean enabled) {
        this.nightVisionEnabled = enabled;
        System.out.println("[SecurityCamera] " + name + " night vision: " + (enabled ? "ENABLED" : "DISABLED"));
    }

    public void setRecordingSilent(boolean recording) {
        this.isRecording = recording;
    }

    public void setNightVisionSilent(boolean enabled) {
        this.nightVisionEnabled = enabled;
    }

    @Override
    public String getDeviceType() {
        return "SecurityCamera";
    }

    @Override
    public String getStatus() {
        return String.format("[ID: %s] Type: Security Camera| Name: %-18s | State: %-3s | Recording: %-3s | Night Vision: %-3s",
                deviceId, name, (powerStatus ? "ON" : "OFF"), (isRecording ? "YES" : "NO"), (nightVisionEnabled ? "ON" : "OFF"));
    }

    @Override
    public void applyRoutine(String routineName) {
        if (routineName.equalsIgnoreCase("Night Mode")) {
            turnOn();
            setRecording(true);
            this.nightVisionEnabled = true;
            System.out.println("[SecurityCamera] " + name + " night vision forcefully enabled.");
        }
    }
}