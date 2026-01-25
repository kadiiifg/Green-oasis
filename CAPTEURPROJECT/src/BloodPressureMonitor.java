public class BloodPressureMonitor extends IoTDevice {
    private int systolic;
    private int diastolic;

    public BloodPressureMonitor(String id, String name, boolean isSubscribed, int systolic, int diastolic) {
        super(id, name, isSubscribed);
        this.systolic = systolic;
        this.diastolic = diastolic;
    }

    // Getters et setters pour systolic et diastolic

    @Override
    public String getType() {
        return "Tensiomètre connecté";
    }
}