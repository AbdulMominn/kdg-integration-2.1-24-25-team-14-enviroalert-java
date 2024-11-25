package be.kdg.enviroalert.domain;

public enum Gender {
    Male("Male"),
    Female("Female");
    private String displayName;

    Gender(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
