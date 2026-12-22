import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SmartHomeGUI extends JFrame {
    private final HomeHub hub;
    private final JPanel cardsGridPanel;
    private final JTextArea activityLog;
    private final JLabel lblTotalCount;
    private final JLabel lblActiveCount;
    private final JLabel lblSecurityState;

    // Modern Dark Slate Color Palette
    private static final Color BG_MAIN = new Color(18, 22, 31);
    private static final Color BG_SIDEBAR = new Color(24, 30, 42);
    private static final Color BG_CARD = new Color(30, 38, 54);
    private static final Color BG_CARD_ON = new Color(35, 47, 68);
    private static final Color BORDER_SUBTLE = new Color(52, 63, 86);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_BLUE_HOVER = new Color(37, 99, 235);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);

    public SmartHomeGUI(HomeHub hub) {
        this.hub = hub;
        applyModernLookAndFeel();

        setTitle("Smart Home Automation Hub");
        setSize(1120, 700);
        setMinimumSize(new Dimension(920, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(0, 0));

        // ==================== LEFT SIDEBAR ====================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, BORDER_SUBTLE),
                new EmptyBorder(22, 18, 22, 18)
        ));

        JLabel appTitle = new JLabel("SMART HOME");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(TEXT_PRIMARY);
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSubtitle = new JLabel("Control & Automation Center");
        appSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSubtitle.setForeground(TEXT_MUTED);
        appSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(appTitle);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(appSubtitle);
        sidebar.add(Box.createVerticalStrut(24));

        sidebar.add(createSectionLabel("QUICK CONTROLS"));
        sidebar.add(Box.createVerticalStrut(8));

        JButton btnPowerAllOn = createSidebarButton("Power ON All", ACCENT_GREEN);
        JButton btnPowerAllOff = createSidebarButton("Power OFF All", ACCENT_RED);
        JButton btnRoutine = createSidebarButton("Trigger Routine", ACCENT_PURPLE);

        sidebar.add(btnPowerAllOn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnPowerAllOff);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnRoutine);
        sidebar.add(Box.createVerticalStrut(22));

        sidebar.add(createSectionLabel("DEVICES"));
        sidebar.add(Box.createVerticalStrut(8));

        JButton btnRegister = createSidebarButton("+ Register Device", ACCENT_BLUE);
        JButton btnRemove = createSidebarButton("- Remove Device", new Color(71, 85, 105));

        sidebar.add(btnRegister);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnRemove);
        sidebar.add(Box.createVerticalStrut(22));

        sidebar.add(createSectionLabel("FILE PERSISTENCE"));
        sidebar.add(Box.createVerticalStrut(8));

        JButton btnSave = createSidebarButton("Save State to File", new Color(14, 116, 144));
        JButton btnLoad = createSidebarButton("Load State from File", new Color(51, 65, 85));

        sidebar.add(btnSave);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLoad);
        sidebar.add(Box.createVerticalGlue());

        JLabel footerHint = new JLabel("<html><span style='color:#94a3b8;font-size:10px;'>Tip: Click any card's switch or Settings button to customize.</span></html>");
        footerHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footerHint);

        add(sidebar, BorderLayout.WEST);

        // ==================== MAIN CONTENT AREA ====================
        JPanel mainArea = new JPanel(new BorderLayout(16, 16));
        mainArea.setBackground(BG_MAIN);
        mainArea.setBorder(new EmptyBorder(20, 22, 18, 22));

        // Top KPI Header Bar
        JPanel statsBar = new JPanel(new GridLayout(1, 3, 14, 0));
        statsBar.setOpaque(false);

        lblTotalCount = new JLabel("0");
        lblActiveCount = new JLabel("0");
        lblSecurityState = new JLabel("STANDBY");

        statsBar.add(createStatTile("REGISTERED DEVICES", lblTotalCount, ACCENT_BLUE));
        statsBar.add(createStatTile("ACTIVE / POWERED ON", lblActiveCount, ACCENT_GREEN));
        statsBar.add(createStatTile("SECURITY CAMERAS", lblSecurityState, ACCENT_AMBER));

        mainArea.add(statsBar, BorderLayout.NORTH);

        // Center Device Cards Grid inside ScrollPane
        cardsGridPanel = new JPanel(new GridLayout(0, 2, 14, 14));
        cardsGridPanel.setBackground(BG_MAIN);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(BG_MAIN);
        gridWrapper.add(cardsGridPanel, BorderLayout.NORTH);

        JScrollPane cardsScroll = new JScrollPane(gridWrapper);
        cardsScroll.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                "  CONNECTED SMART DEVICES  ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 11),
                TEXT_MUTED
        ));
        cardsScroll.setBackground(BG_MAIN);
        cardsScroll.getViewport().setBackground(BG_MAIN);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(16);

        mainArea.add(cardsScroll, BorderLayout.CENTER);

        // Bottom Live Activity Console
        activityLog = new JTextArea(5, 40);
        activityLog.setEditable(false);
        activityLog.setBackground(new Color(13, 17, 24));
        activityLog.setForeground(new Color(167, 243, 208));
        activityLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        activityLog.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane logScroll = new JScrollPane(activityLog);
        logScroll.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                "  SYSTEM ACTIVITY LOG  ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 11),
                TEXT_MUTED
        ));
        logScroll.setBackground(BG_MAIN);

        mainArea.add(logScroll, BorderLayout.SOUTH);
        add(mainArea, BorderLayout.CENTER);

        // ==================== EVENT LISTENERS ====================
        btnPowerAllOn.addActionListener(e -> {
            hub.powerAllOn();
            log("Powered ON all registered devices.");
            refreshDashboard();
        });

        btnPowerAllOff.addActionListener(e -> {
            for (SmartDevice d : hub.getDevices()) {
                d.turnOff();
                if (d instanceof SecurityCamera) {
                    ((SecurityCamera) d).setRecording(false);
                }
            }
            log("Powered OFF all registered devices.");
            refreshDashboard();
        });

        btnRoutine.addActionListener(e -> triggerRoutineDialog());
        btnRegister.addActionListener(e -> registerDeviceDialog());
        btnRemove.addActionListener(e -> removeDeviceDialog());
        btnSave.addActionListener(e -> saveToFile());
        btnLoad.addActionListener(e -> loadFromFile());

        log("Smart Home Automation Hub initialized.");
        refreshDashboard();
    }

    private void applyModernLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createSidebarButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(baseColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(205, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));

        Color hoverColor = baseColor.brighter();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });
        return btn;
    }

    private JPanel createStatTile(String title, JLabel valueLabel, Color accent) {
        JPanel tile = new JPanel(new BorderLayout(0, 6));
        tile.setBackground(BG_CARD);
        tile.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, accent),
                new CompoundBorder(
                        new LineBorder(BORDER_SUBTLE, 1),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_PRIMARY);

        tile.add(lblTitle, BorderLayout.NORTH);
        tile.add(valueLabel, BorderLayout.CENTER);
        return tile;
    }

    private void refreshDashboard() {
        List<SmartDevice> devices = hub.getDevices();
        cardsGridPanel.removeAll();

        int activeCount = 0;
        int recordingCams = 0;
        int totalCams = 0;

        for (SmartDevice d : devices) {
            if (d.isOn()) activeCount++;
            if (d instanceof SecurityCamera) {
                totalCams++;
                if (((SecurityCamera) d).isRecording()) recordingCams++;
            }
            cardsGridPanel.add(buildDeviceCard(d));
        }

        if (devices.isEmpty()) {
            JLabel emptyLbl = new JLabel("No devices registered. Click '+ Register Device' on the left to add one.");
            emptyLbl.setForeground(TEXT_MUTED);
            emptyLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyLbl.setBorder(new EmptyBorder(20, 10, 20, 10));
            cardsGridPanel.add(emptyLbl);
        }

        lblTotalCount.setText(String.valueOf(devices.size()));
        lblActiveCount.setText(activeCount + " / " + devices.size());
        if (totalCams == 0) {
            lblSecurityState.setText("NO CAMERAS");
            lblSecurityState.setForeground(TEXT_MUTED);
        } else if (recordingCams > 0) {
            lblSecurityState.setText(recordingCams + "/" + totalCams + " RECORDING");
            lblSecurityState.setForeground(ACCENT_GREEN);
        } else {
            lblSecurityState.setText("IDLE (" + totalCams + ")");
            lblSecurityState.setForeground(ACCENT_AMBER);
        }

        cardsGridPanel.revalidate();
        cardsGridPanel.repaint();
    }

    private JPanel buildDeviceCard(SmartDevice device) {
        boolean isOn = device.isOn();
        Color typeColor = getDeviceAccentColor(device);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(isOn ? BG_CARD_ON : BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(isOn ? typeColor : BORDER_SUBTLE, isOn ? 2 : 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        // Top Row: Device Name + Type Badge + Power Toggle Button
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);

        JLabel lblName = new JLabel(device.getName());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(TEXT_PRIMARY);

        JLabel lblMeta = new JLabel(device.getDeviceType().toUpperCase() + "  •  ID: " + device.getDeviceId());
        lblMeta.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMeta.setForeground(typeColor);

        titleStack.add(lblName);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(lblMeta);

        JButton btnPower = new JButton(isOn ? "● ON" : "○ OFF");
        btnPower.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPower.setForeground(Color.WHITE);
        btnPower.setBackground(isOn ? ACCENT_GREEN : new Color(71, 85, 105));
        btnPower.setFocusPainted(false);
        btnPower.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPower.setPreferredSize(new Dimension(84, 32));
        btnPower.addActionListener(e -> {
            if (device.isOn()) {
                device.turnOff();
                log("Turned OFF " + device.getName() + " [" + device.getDeviceId() + "]");
            } else {
                device.turnOn();
                log("Turned ON " + device.getName() + " [" + device.getDeviceId() + "]");
            }
            refreshDashboard();
        });

        topRow.add(titleStack, BorderLayout.CENTER);
        topRow.add(btnPower, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        // Middle Row: Device-Specific Live Metrics
        JPanel detailsPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        detailsPanel.setOpaque(false);

        if (device instanceof Light) {
            Light l = (Light) device;
            detailsPanel.add(createMetricLabel("Brightness: " + l.getBrightness() + "%"));
            detailsPanel.add(createMetricLabel("Color Tone: " + l.getColor()));
        } else if (device instanceof Thermostat) {
            Thermostat t = (Thermostat) device;
            detailsPanel.add(createMetricLabel(String.format("Target Temp: %.1f °C", t.getTargetTemperature())));
            detailsPanel.add(createMetricLabel("Operating Mode: " + t.getMode()));
        } else if (device instanceof SecurityCamera) {
            SecurityCamera c = (SecurityCamera) device;
            detailsPanel.add(createMetricLabel("Recording: " + (c.isRecording() ? "ACTIVE (YES)" : "PAUSED (NO)")));
            detailsPanel.add(createMetricLabel("Night Vision: " + (c.isNightVisionEnabled() ? "ENABLED" : "DISABLED")));
        }

        card.add(detailsPanel, BorderLayout.CENTER);

        // Bottom Row: Quick Inline Controls + Settings Button
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomRow.setOpaque(false);

        if (device instanceof Thermostat) {
            Thermostat t = (Thermostat) device;
            JButton btnMinus = createMiniButton("-1°C");
            JButton btnPlus = createMiniButton("+1°C");
            btnMinus.addActionListener(e -> {
                double next = t.getTargetTemperature() - 1.0;
                if (next < 16.0) {
                    JOptionPane.showMessageDialog(this, "Temperature " + next + "°C is Too Cold! (Min 16.0°C)", "Too Cold", JOptionPane.WARNING_MESSAGE);
                } else {
                    t.setTargetTemperature(next);
                    log(t.getName() + " temperature set to " + next + "°C");
                    refreshDashboard();
                }
            });
            btnPlus.addActionListener(e -> {
                double next = t.getTargetTemperature() + 1.0;
                if (next > 30.0) {
                    JOptionPane.showMessageDialog(this, "Temperature " + next + "°C is Too Hot! (Max 30.0°C)", "Too Hot", JOptionPane.WARNING_MESSAGE);
                } else {
                    t.setTargetTemperature(next);
                    log(t.getName() + " temperature set to " + next + "°C");
                    refreshDashboard();
                }
            });
            bottomRow.add(btnMinus);
            bottomRow.add(btnPlus);
        } else if (device instanceof Light) {
            Light l = (Light) device;
            JButton btnDim = createMiniButton("-20%");
            JButton btnBright = createMiniButton("+20%");
            btnDim.addActionListener(e -> {
                int next = Math.max(0, l.getBrightness() - 20);
                l.setBrightness(next);
                log(l.getName() + " brightness set to " + next + "%");
                refreshDashboard();
            });
            btnBright.addActionListener(e -> {
                int next = Math.min(100, l.getBrightness() + 20);
                l.setBrightness(next);
                log(l.getName() + " brightness set to " + next + "%");
                refreshDashboard();
            });
            bottomRow.add(btnDim);
            bottomRow.add(btnBright);
        } else if (device instanceof SecurityCamera) {
            SecurityCamera c = (SecurityCamera) device;
            JButton btnRec = createMiniButton(c.isRecording() ? "Stop Rec" : "Start Rec");
            btnRec.addActionListener(e -> {
                c.setRecording(!c.isRecording());
                log(c.getName() + " recording " + (c.isRecording() ? "started" : "stopped"));
                refreshDashboard();
            });
            bottomRow.add(btnRec);
        }

        JButton btnSettings = createMiniButton("Settings ⚙");
        btnSettings.setBackground(ACCENT_BLUE_HOVER);
        btnSettings.addActionListener(e -> openSettingsForDevice(device));
        bottomRow.add(btnSettings);

        card.add(bottomRow, BorderLayout.SOUTH);
        return card;
    }

    private JLabel createMetricLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JButton createMiniButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(51, 65, 85));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 10, 6, 10));
        return btn;
    }

    private Color getDeviceAccentColor(SmartDevice d) {
        if (d instanceof Light) return ACCENT_AMBER;
        if (d instanceof Thermostat) return new Color(56, 189, 248);
        if (d instanceof SecurityCamera) return new Color(168, 85, 247);
        return ACCENT_BLUE;
    }

    private void openSettingsForDevice(SmartDevice target) {
        if (target instanceof Light) {
            Light light = (Light) target;
            String[] options = {"Toggle ON / OFF", "Set Brightness (0 - 100%)", "Change Color"};
            String choice = (String) JOptionPane.showInputDialog(
                    this, "Configure " + light.getName() + ":", "Light Settings",
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == null) return;

            if ("Toggle ON / OFF".equals(choice)) {
                if (light.isOn()) light.turnOff();
                else light.turnOn();
                log("Toggled power for " + light.getName());
            } else if (choice.startsWith("Set Brightness")) {
                String valStr = JOptionPane.showInputDialog(this, "Enter brightness (0 - 100):", light.getBrightness());
                if (valStr == null) return;
                try {
                    int b = Integer.parseInt(valStr.trim());
                    if (b < 0 || b > 100) {
                        JOptionPane.showMessageDialog(this, "Brightness must be between 0 and 100.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    } else {
                        light.setBrightness(b);
                        log(light.getName() + " brightness set to " + b + "%");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid whole number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if ("Change Color".equals(choice)) {
                String[] colors = {"Warm White", "Cool Daylight", "Soft Blue", "Amber", "Emerald Green", "Custom..."};
                String picked = (String) JOptionPane.showInputDialog(
                        this, "Select light color:", "Light Color",
                        JOptionPane.PLAIN_MESSAGE, null, colors, light.getColor());
                if (picked == null) return;
                if ("Custom...".equals(picked)) {
                    String custom = JOptionPane.showInputDialog(this, "Enter custom color name:", light.getColor());
                    if (custom != null && !custom.trim().isEmpty()) {
                        light.setColor(custom.trim());
                        log(light.getName() + " color changed to " + custom.trim());
                    }
                } else {
                    light.setColor(picked);
                    log(light.getName() + " color changed to " + picked);
                }
            }
        } else if (target instanceof Thermostat) {
            Thermostat thermo = (Thermostat) target;
            String[] options = {"Toggle ON / OFF", "Set Temperature (16.0 - 30.0 °C)", "Change Mode (COOL / HEAT / ECO)"};
            String choice = (String) JOptionPane.showInputDialog(
                    this, "Configure " + thermo.getName() + ":", "Thermostat Settings",
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == null) return;

            if ("Toggle ON / OFF".equals(choice)) {
                if (thermo.isOn()) thermo.turnOff();
                else thermo.turnOn();
                log("Toggled power for " + thermo.getName());
            } else if (choice.startsWith("Set Temperature")) {
                String tempStr = JOptionPane.showInputDialog(this, "Enter target temperature (16.0 - 30.0 °C):", thermo.getTargetTemperature());
                if (tempStr == null) return;
                try {
                    double temp = Double.parseDouble(tempStr.trim());
                    if (temp < 16.0) {
                        JOptionPane.showMessageDialog(this,
                                "Temperature " + temp + "°C is Too Cold! (Min 16.0°C)",
                                "Too Cold", JOptionPane.WARNING_MESSAGE);
                        log("[Blocked] Rejected " + temp + "°C (Too Cold) on " + thermo.getName());
                    } else if (temp > 30.0) {
                        JOptionPane.showMessageDialog(this,
                                "Temperature " + temp + "°C is Too Hot! (Max 30.0°C)",
                                "Too Hot", JOptionPane.WARNING_MESSAGE);
                        log("[Blocked] Rejected " + temp + "°C (Too Hot) on " + thermo.getName());
                    } else {
                        thermo.setTargetTemperature(temp);
                        log(thermo.getName() + " temperature updated to " + temp + "°C");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (choice.startsWith("Change Mode")) {
                String[] modes = {"COOL", "HEAT", "ECO"};
                String mode = (String) JOptionPane.showInputDialog(
                        this, "Select operating mode:", "Thermostat Mode",
                        JOptionPane.PLAIN_MESSAGE, null, modes, thermo.getMode());
                if (mode != null) {
                    thermo.setMode(mode);
                    log(thermo.getName() + " mode set to " + mode);
                }
            }
        } else if (target instanceof SecurityCamera) {
            SecurityCamera cam = (SecurityCamera) target;
            String[] options = {"Toggle ON / OFF", "Toggle Recording", "Toggle Night Vision"};
            String choice = (String) JOptionPane.showInputDialog(
                    this, "Configure " + cam.getName() + ":", "Camera Settings",
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == null) return;

            if ("Toggle ON / OFF".equals(choice)) {
                if (cam.isOn()) cam.turnOff();
                else cam.turnOn();
                log("Toggled power for " + cam.getName());
            } else if ("Toggle Recording".equals(choice)) {
                cam.setRecording(!cam.isRecording());
                log(cam.getName() + " recording set to " + (cam.isRecording() ? "ACTIVE" : "PAUSED"));
            } else if ("Toggle Night Vision".equals(choice)) {
                cam.setNightVisionEnabled(!cam.isNightVisionEnabled());
                log(cam.getName() + " night vision set to " + (cam.isNightVisionEnabled() ? "ON" : "OFF"));
            }
        }

        refreshDashboard();
    }

    private void registerDeviceDialog() {
        String[] types = {"Light", "Thermostat", "SecurityCamera"};
        String selectedType = (String) JOptionPane.showInputDialog(
                this, "Select device type:", "Register New Device",
                JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (selectedType == null) return;

        String id = JOptionPane.showInputDialog(this, "Enter Device ID (e.g., LGT-102):");
        if (id == null || id.trim().isEmpty()) return;

        String name = JOptionPane.showInputDialog(this, "Enter Device Name (e.g., Bedroom Light):");
        if (name == null || name.trim().isEmpty()) return;

        switch (selectedType) {
            case "Light":
                hub.addDevice(new Light(id.trim(), name.trim()));
                break;
            case "Thermostat":
                hub.addDevice(new Thermostat(id.trim(), name.trim()));
                break;
            case "SecurityCamera":
                hub.addDevice(new SecurityCamera(id.trim(), name.trim()));
                break;
        }
        log("Registered new " + selectedType + ": " + name.trim() + " [" + id.trim() + "]");
        refreshDashboard();
    }

    private void removeDeviceDialog() {
        List<SmartDevice> devices = hub.getDevices();
        if (devices.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No devices to remove.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] labels = new String[devices.size()];
        for (int i = 0; i < devices.size(); i++) {
            SmartDevice d = devices.get(i);
            labels[i] = d.getName() + " [" + d.getDeviceId() + "]";
        }

        String selected = (String) JOptionPane.showInputDialog(
                this, "Select device to remove:", "Remove Device",
                JOptionPane.PLAIN_MESSAGE, null, labels, labels[0]);
        if (selected == null) return;

        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals(selected)) {
                SmartDevice removed = devices.remove(i);
                log("Removed device: " + removed.getName() + " [" + removed.getDeviceId() + "]");
                break;
            }
        }
        refreshDashboard();
    }

    private void triggerRoutineDialog() {
        String[] routines = {"Night Mode", "Morning Mode"};
        String routine = (String) JOptionPane.showInputDialog(
                this, "Select automation routine:", "Trigger Routine",
                JOptionPane.PLAIN_MESSAGE, null, routines, routines[0]);
        if (routine != null && !routine.trim().isEmpty()) {
            hub.triggerRoutine(routine.trim());
            log("Executed routine: " + routine.trim());
            refreshDashboard();
        }
    }

    private void saveToFile() {
        try {
            DeviceStorage.saveDevices(hub.getDevices());
            log("Saved " + hub.getDevices().size() + " device(s) to smart_home_devices.txt");
            JOptionPane.showMessageDialog(this, "Devices saved to smart_home_devices.txt", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromFile() {
        try {
            List<SmartDevice> loaded = DeviceStorage.loadDevices();
            if (loaded.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No saved devices found in smart_home_devices.txt", "Load", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            hub.getDevices().clear();
            for (SmartDevice d : loaded) {
                hub.addDevice(d);
            }
            log("Loaded " + loaded.size() + " device(s) from smart_home_devices.txt");
            refreshDashboard();
            JOptionPane.showMessageDialog(this, "Loaded " + loaded.size() + " device(s) from file.", "Loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void log(String message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        activityLog.append("[" + time + "] " + message + "\n");
        activityLog.setCaretPosition(activityLog.getDocument().getLength());
    }
}