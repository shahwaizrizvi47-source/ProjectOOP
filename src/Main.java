import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        HomeHub hub = new HomeHub();
        hub.addDevice(new Light("LGT-101", "Living Room Light"));
        hub.addDevice(new Thermostat("THR-202", "Hallway Thermo"));
        hub.addDevice(new SecurityCamera("CAM-303", "Front Door Cam"));

        SwingUtilities.invokeLater(() -> new SmartHomeGUI(hub).setVisible(true));
    }
}