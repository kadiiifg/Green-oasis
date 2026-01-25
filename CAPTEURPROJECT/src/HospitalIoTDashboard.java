import javax.swing.*;
import java.awt.*;

public class HospitalIoTDashboard extends JFrame {
    private IoTManager manager;
    private DefaultListModel<String> listModel;
    private JList<String> deviceList;

    public HospitalIoTDashboard() {
        manager = new IoTManager();
        listModel = new DefaultListModel<>();
        deviceList = new JList<>(listModel);

        setTitle("Gestion des IoT - Hôpital Intelligent");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel de contrôle
        JPanel controlPanel = new JPanel();
        JButton addButton = new JButton("Ajouter un appareil");
        JButton removeButton = new JButton("Supprimer");
        JButton alarmButton = new JButton("Activer/Désactiver Alarme");

        controlPanel.add(addButton);
        controlPanel.add(removeButton);
        controlPanel.add(alarmButton);

        // Ajout des composants
        add(new JScrollPane(deviceList), BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        // Actions des boutons
        addButton.addActionListener(e -> addDeviceDialog());
        removeButton.addActionListener(e -> removeDevice());
        alarmButton.addActionListener(e -> toggleAlarm());

        // Exemple d'appareils
        manager.addDevice(new SmartPillbox("P001", "Pilulier Chambre 101", true, 10));
        manager.addDevice(new BloodPressureMonitor("T001", "Tensiomètre Urgence", false, 120, 80));
        refreshDeviceList();
    }

    private void addDeviceDialog() {
        // Boîte de dialogue pour ajouter un appareil (simplifiée)
        String[] options = {"Pilulier", "Tensiomètre"};
        String choice = (String) JOptionPane.showInputDialog(this, "Choisir un type d'appareil",
                "Ajouter un appareil", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice != null) {
            String id = JOptionPane.showInputDialog("ID de l'appareil :");
            String name = JOptionPane.showInputDialog("Nom de l'appareil :");
            boolean subscribed = JOptionPane.showConfirmDialog(this, "Avec abonnement ?") == JOptionPane.YES_OPTION;

            if (choice.equals("Pilulier")) {
                int pills = Integer.parseInt(JOptionPane.showInputDialog("Nombre de pilules :"));
                manager.addDevice(new SmartPillbox(id, name, subscribed, pills));
            } else if (choice.equals("Tensiomètre")) {
                int sys = Integer.parseInt(JOptionPane.showInputDialog("Pression systolique :"));
                int dia = Integer.parseInt(JOptionPane.showInputDialog("Pression diastolique :"));
                manager.addDevice(new BloodPressureMonitor(id, name, subscribed, sys, dia));
            }
            refreshDeviceList();
        }
    }

    private void removeDevice() {
        int index = deviceList.getSelectedIndex();
        if (index != -1) {
            String selected = listModel.get(index);
            String id = selected.split(" - ")[0]; // Extrait l'ID
            manager.removeDevice(id);
            refreshDeviceList();
        }
    }

    private void toggleAlarm() {
        int index = deviceList.getSelectedIndex();
        if (index != -1) {
            String selected = listModel.get(index);
            String id = selected.split(" - ")[0];
            IoTDevice device = manager.findDeviceById(id);
            if (device != null) {
                device.setAlarmTriggered(!device.isAlarmTriggered());
                refreshDeviceList();
            }
        }
    }

    private void refreshDeviceList() {
        listModel.clear();
        for (IoTDevice device : manager.getDevices()) {
            String status = device.isAlarmTriggered() ? "🚨 ALARME" : "✅ OK";
            listModel.addElement(device.getId() + " - " + device.getName() + " (" + device.getType() + ") - " + status);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HospitalIoTDashboard().setVisible(true);
        });
    }
}