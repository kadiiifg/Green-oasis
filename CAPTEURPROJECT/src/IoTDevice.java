public abstract class IoTDevice {
    protected String id;
    protected String name;
    protected boolean isSubscribed;
    protected boolean alarmTriggered;

    public IoTDevice(String id, String name, boolean isSubscribed) {
        this.id = id;
        this.name = name;
        this.isSubscribed = isSubscribed;
        this.alarmTriggered = false;
    }

    // Getters et setters
    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isSubscribed() { return isSubscribed; }
    public boolean isAlarmTriggered() { return alarmTriggered; }

    public void setAlarmTriggered(boolean alarmTriggered) {
        this.alarmTriggered = alarmTriggered;
    }

    public abstract String getType();
}