package be.kdg.enviroalert.domain;

import jakarta.persistence.Entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private String street;

    @Enumerated(EnumType.STRING)
    private BuildingType buildingType;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WifiData> wifiData = new ArrayList<>();

    public Building() {
    }

    public Building(String location, String street, BuildingType buildingType, User user) {
        this.location = location;
        this.street = street;
        this.buildingType = buildingType;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public String getStreet() {
        return street;
    }

    public BuildingType getBuildingType() {
        return buildingType;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public List<WifiData> getWifiData() {
        return wifiData;
    }

    public void addWifiData(WifiData data) {
        if (wifiData == null) wifiData = new ArrayList<>();
        wifiData.add(data);
    }

    @Override
    public String toString() {
        return "Building{" +
                "id=" + id +
                ", location='" + location + '\'' +
                ", street='" + street + '\'' +
                ", buildingType=" + buildingType +
                ", user=" + user +
                '}';
    }
}
