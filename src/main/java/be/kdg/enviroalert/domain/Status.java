package be.kdg.enviroalert.domain;

public enum Status {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    WARNING("Warning");

    private String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
