package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.persistence.*;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;

import java.util.UUID;

@Entity
@Table(name = "plant_species")
public class PlantSpeciesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /* Species ID in the perenual API */
    @Column(nullable = false, name = "perenual_species_id")
    private Integer perenualSpeciesId;

    @Column(nullable = true, name = "common_name", length = 255)
    private String commonName;

    @Column(nullable = false, name = "scientific_name", length = 255)
    private String scientificName;

    @Column(nullable = false, name= "watering_interval")
    private Integer wateringInterval;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "watering_interval_unit")
    private WateringIntervalUnit wateringIntervalUnit;

    @Column(nullable = false, name = "indoor")
    private boolean indoor;

    static PlantSpeciesEntity fromDomain(PlantSpecies species) {
        PlantSpeciesEntity entity = new PlantSpeciesEntity();
        entity.map(species);
        return entity;
    }

    void map(PlantSpecies species) {
        id = species.id();
        perenualSpeciesId = species.perenualSpeciesId();
        commonName = species.commonName();
        scientificName = species.scientificName();
        wateringInterval = species.wateringInterval();
        wateringIntervalUnit = species.wateringIntervalUnit();
        indoor = species.indoor();
    }

    public PlantSpecies toDomain() {
        return new PlantSpecies(
                id,
                perenualSpeciesId,
                commonName,
                scientificName,
                wateringInterval,
                wateringIntervalUnit,
                indoor);
    }
}
