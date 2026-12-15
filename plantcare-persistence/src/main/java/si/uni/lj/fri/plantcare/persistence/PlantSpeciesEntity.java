package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "plant_species")
public class PlantSpeciesEntity {
    @Id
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
}
