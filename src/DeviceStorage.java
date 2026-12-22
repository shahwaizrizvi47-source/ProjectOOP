import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DeviceStorage {
    private static final String DEFAULT_FILE = "smart_home_devices.txt";

    public static void saveDevices(List<SmartDevice> devices) throws IOException {
        saveDevices(devices, DEFAULT_FILE);
    }

    public static void saveDevices(List<SmartDevice> devices, String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (SmartDevice d : devices) {
                if (d instanceof Light) {
                    Light l = (Light) d;
                    writer.write(String.format("LIGHT|%s|%s|%b|%d|%s",
                            l.getDeviceId(), l.getName(), l.isOn(), l.getBrightness(), l.getColor()));
                } else if (d instanceof Thermostat) {
                    Thermostat t = (Thermostat) d;
                    writer.write(String.format("THERMOSTAT|%s|%s|%b|%.1f|%s",
                            t.getDeviceId(), t.getName(), t.isOn(), t.getTargetTemperature(), t.getMode()));
                } else if (d instanceof SecurityCamera) {
                    SecurityCamera c = (SecurityCamera) d;
                    writer.write(String.format("CAMERA|%s|%s|%b|%b|%b",
                            c.getDeviceId(), c.getName(), c.isOn(), c.isRecording(), c.isNightVisionEnabled()));
                }
                writer.newLine();
            }
        }
    }

    public static List<SmartDevice> loadDevices() throws IOException {
        return loadDevices(DEFAULT_FILE);
    }

    public static List<SmartDevice> loadDevices(String fileName) throws IOException {
        File file = new File(fileName);
        List<SmartDevice> loaded = new ArrayList<>();
        if (!file.exists()) {
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 4) continue;

                String type = parts[0];
                String id = parts[1];
                String name = parts[2];
                boolean powerOn = Boolean.parseBoolean(parts[3]);

                switch (type) {
                    case "LIGHT": {
                        Light l = new Light(id, name);
                        if (parts.length >= 5) l.setBrightnessSilent(Integer.parseInt(parts[4]));
                        if (parts.length >= 6) l.setColorSilent(parts[5]);
                        if (powerOn) l.turnOnSilent();
                        loaded.add(l);
                        break;
                    }
                    case "THERMOSTAT": {
                        Thermostat t = new Thermostat(id, name);
                        if (parts.length >= 5) t.setTargetTemperatureSilent(Double.parseDouble(parts[4]));
                        if (parts.length >= 6) t.setModeSilent(parts[5]);
                        if (powerOn) t.turnOnSilent();
                        loaded.add(t);
                        break;
                    }
                    case "CAMERA": {
                        SecurityCamera c = new SecurityCamera(id, name);
                        if (parts.length >= 5) c.setRecordingSilent(Boolean.parseBoolean(parts[4]));
                        if (parts.length >= 6) c.setNightVisionSilent(Boolean.parseBoolean(parts[5]));
                        if (powerOn) c.turnOnSilent();
                        loaded.add(c);
                        break;
                    }
                }
            }
        }
        return loaded;
    }
}