import java.util.ArrayList;
import java.util.List;

public class IoTManager {
    private List<IoTDevice> devices;

    public IoTManager() {
        this.devices = new ArrayList<>();
    }

    public void addDevice(IoTDevice device) {
        devices.add(device);
    }

    public void removeDevice(String id) {
        devices.removeIf(device -> device.getId().equals(id));
    }

    public List<IoTDevice> getDevices() {
        return devices;
    }

    public IoTDevice findDeviceById(String id) {
        return devices.stream()
                .filter(device -> device.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}