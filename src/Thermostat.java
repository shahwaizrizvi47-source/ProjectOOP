public class Thermostat extends SmartDevice {
    private double targetTemperature;
    private String mode;

    public Thermostat(String deviceId, String name) {
        super(deviceId, name);
        this.targetTemperature = 22.0;
        this.mode = "COOL";
    }

    public double getTargetTemperature() {
        return targetTemperature;
    }

    public String getMode() {
        return mode;
    }

    public void setTargetTemperature(double temp) {
        if (temp < 16.0) {
            System.out.println("[Error] Temperature " + temp + "°C is Too Cold! (Minimum allowed is 16.0°C)");
        } else if (temp > 30.0) {
            System.out.println("[Error] Temperature " + temp + "°C is Too Hot! (Maximum allowed is 30.0°C)");
        } else {
            this.targetTemperature = temp;
            System.out.println("[Thermostat] " + name + " target temperature updated to " + temp + "°C.");
        }
    }

    public void setMode(String mode) {
        if (mode != null && !mode.trim().isEmpty()) {
            this.mode = mode.trim().toUpperCase();
            System.out.println("[Thermostat] " + name + " mode set to " + this.mode + ".");
        }
    }

    public void setTargetTemperatureSilent(double temp) {
        if (temp >= 16.0 && temp <= 30.0) {
            this.targetTemperature = temp;
        }
    }

    public void setModeSilent(String mode) {
        if (mode != null && !mode.trim().isEmpty()) {
            this.mode = mode.trim().toUpperCase();
        }
    }

    @Override
    public String getDeviceType() {
        return "Thermostat";
    }

    @Override
    public String getStatus() {
        return String.format("[ID: %s] Type: Thermostat     | Name: %-18s | State: %-3s | Temp: %4.1f°C | Mode: %s",
                deviceId, name, (powerStatus ? "ON" : "OFF"), targetTemperature, mode);
    }

    @Override
    public void applyRoutine(String routineName) {
        if (routineName.equalsIgnoreCase("Night Mode")) {
            turnOn();
            this.targetTemperature = 19.0;
            this.mode = "ECO";
            System.out.println("[Thermostat] " + name + " set to Eco Mode (19.0°C).");
        }
    }
}