public class Light extends SmartDevice {
    private int brightness;
    private String color;

    public Light(String deviceId, String name) {
        super(deviceId, name);
        this.brightness = 80;
        this.color = "Warm White";
    }

    public int getBrightness() {
        return brightness;
    }

    public String getColor() {
        return color;
    }

    public void setBrightness(int brightness) {
        if (brightness < 0) {
            System.out.println("[Error] Brightness cannot be below 0%.");
        } else if (brightness > 100) {
            System.out.println("[Error] Brightness cannot exceed 100%.");
        } else {
            this.brightness = brightness;
            System.out.println("[Light] " + name + " brightness adjusted to " + brightness + "%.");
        }
    }

    public void setColor(String color) {
        if (color != null && !color.trim().isEmpty()) {
            this.color = color.trim();
            System.out.println("[Light] " + name + " color set to " + this.color + ".");
        }
    }

    public void setBrightnessSilent(int brightness) {
        if (brightness >= 0 && brightness <= 100) {
            this.brightness = brightness;
        }
    }

    public void setColorSilent(String color) {
        if (color != null && !color.trim().isEmpty()) {
            this.color = color.trim();
        }
    }

    @Override
    public String getDeviceType() {
        return "Light";
    }

    @Override
    public String getStatus() {
        return String.format("[ID: %s] Type: Light          | Name: %-18s | State: %-3s | Brightness: %3d%% | Color: %s",
                deviceId, name, (powerStatus ? "ON" : "OFF"), brightness, color);
    }

    @Override
    public void applyRoutine(String routineName) {
        if (routineName.equalsIgnoreCase("Night Mode")) {
            turnOff();
        } else if (routineName.equalsIgnoreCase("Morning Mode")) {
            turnOn();
            setBrightness(100);
        }
    }
}