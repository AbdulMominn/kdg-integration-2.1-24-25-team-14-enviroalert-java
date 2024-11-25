package be.kdg.enviroalert.domain;

public enum BuildingType {
    RESIDENTIAL("Residential Building"),
    COMMERCIAL("Commercial Building"),
    INDUSTRIAL("Industrial Sector"),
    EDUCATIONAL("Educational Institution"),
    HOSPITALITY("Hospitality Venue");

    private String displayName;

    BuildingType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
