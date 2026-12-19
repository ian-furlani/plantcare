package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "plant_species")
public class PlantSpeciesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, name = "perenual_species_id")
    private Integer perenualSpeciesId;

    @Column(nullable = true, name = "common_name", length = 255)
    private String commonName;

    @Column(nullable = false, name = "scientific_name", length = 255)
    private String scientificName;

    @Column(nullable = false, name = "watering_interval")
    private Integer wateringInterval;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "watering_interval_unit")
    private WateringIntervalUnit wateringIntervalUnit;

    @Column(nullable = false, name = "indoor")
    private boolean indoor;

    public UUID getId() {
        return id;
    }

    public Integer getPerenualSpeciesId() {
        return perenualSpeciesId;
    }

    public void setPerenualSpeciesId(Integer perenualSpeciesId) {
        this.perenualSpeciesId = perenualSpeciesId;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public String getScientificName() {
        return scientificName;
    }

    public void setScientificName(String scientificName) {
        this.scientificName = scientificName;
    }

    public Integer getWateringInterval() {
        return wateringInterval;
    }

    public void setWateringInterval(Integer wateringInterval) {
        this.wateringInterval = wateringInterval;
    }

    public WateringIntervalUnit getWateringIntervalUnit() {
        return wateringIntervalUnit;
    }

    public void setWateringIntervalUnit(WateringIntervalUnit wateringIntervalUnit) {
        this.wateringIntervalUnit = wateringIntervalUnit;
    }

    public boolean isIndoor() {
        return indoor;
    }

    public void setIndoor(boolean indoor) {
        this.indoor = indoor;
    }
}
