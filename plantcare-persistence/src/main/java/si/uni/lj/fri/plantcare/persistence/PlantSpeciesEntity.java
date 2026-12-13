package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "plant_species")
public class PlantSpeciesEntity {
    @Id
    private UUID id;

    @Column(nullable = true, name = "common_name", length = 255)
    private String commonName;

    @Column(nullable = false, name = "scientific_name", length = 255)
    private String scientificName;

    @Column(nullable = false, name = "dryness")
    private Integer dryness;

    @Column(nullable = false, name = "indoor")
    private boolean indoor;
}
