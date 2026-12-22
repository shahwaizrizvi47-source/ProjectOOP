import java.util.ArrayList;
import java.util.List;

public class HomeHub {
    private List<SmartDevice> devices;

    public HomeHub() {
        this.devices = new ArrayList<>();
    }

    public void addDevice(SmartDevice device) {
        devices.add(device);
        System.out.println("[System] Registered: " + device.getName() + " (" + device.getDeviceType() + ")");
    }

    public List<SmartDevice> getDevices() {
        return devices;
    }

    public void powerAllOn() {
        System.out.println("\n--- Powering ON All Devices ---");
        for (SmartDevice device : devices) {
            device.turnOn();
            if (device instanceof SecurityCamera) {
                ((SecurityCamera) device).setRecording(true);
            }
        }
    }

    public void triggerRoutine(String routineName) {
        System.out.println("\n--- Executing Routine: '" + routineName + "' ---");
        for (SmartDevice device : devices) {
            device.applyRoutine(routineName);
        }
    }

    public void printSystemStatus() {
        System.out.println("\n--- System Status Report (Polymorphic Loop) ---");
        System.out.println("------------------------------------------------------------------------------------------------");
        for (int i = 0; i < devices.size(); i++) {
            System.out.println((i + 1) + ". " + devices.get(i).getStatus());
        }
        System.out.println("------------------------------------------------------------------------------------------------");
    }
}