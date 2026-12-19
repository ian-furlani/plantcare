package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "plant_ownership")
public class PlantOwnershipEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plant_species_id", nullable = false)
    private PlantSpeciesEntity plantSpecies;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @Column(name = "dryness_counter", nullable = false)
    private Integer drynessCounter = 0;

    public UUID getId() {
        return id;
    }

    public PlantSpeciesEntity getPlantSpecies() {
        return plantSpecies;
    }

    public void setPlantSpecies(PlantSpeciesEntity plantSpecies) {
        this.plantSpecies = plantSpecies;
    }

    public UserEntity getOwner() {
        return owner;
    }

    public void setOwner(UserEntity owner) {
        this.owner = owner;
    }

    public Integer getDrynessCounter() {
        return drynessCounter;
    }

    public void setDrynessCounter(Integer drynessCounter) {
        this.drynessCounter = drynessCounter;
    }
}
