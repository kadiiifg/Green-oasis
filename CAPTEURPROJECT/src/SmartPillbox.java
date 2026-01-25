public class SmartPillbox extends IoTDevice {
    private int pillCount;

    public SmartPillbox(String id, String name, boolean isSubscribed, int pillCount) {
        super(id, name, isSubscribed);
        this.pillCount = pillCount;
    }

    public int getPillCount() {
        return pillCount;
    }

    public void setPillCount(int pillCount) {
        this.pillCount = pillCount;
    }

    @Override
    public String getType() {
        return "Pilulier connecté";
    }
}