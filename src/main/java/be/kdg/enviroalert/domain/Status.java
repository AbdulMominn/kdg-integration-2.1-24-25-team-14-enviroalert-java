package be.kdg.enviroalert.domain;

public enum Status {
    ACTIVE("Active"),      // Sensor is operational and actively sending data
    INACTIVE("Inactive"),    // Sensor is present but not operational
    FAULTY("Faulty"),      // Sensor has errors or issues
    MAINTENANCE("Maintenance");  // Sensor is under maintenance ;

    private String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
