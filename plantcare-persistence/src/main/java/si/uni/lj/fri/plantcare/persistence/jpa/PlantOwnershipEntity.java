package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;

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

    static PlantOwnershipEntity fromDomain(PlantOwnership ownership, PlantSpeciesEntity species, UserEntity owner) {
        PlantOwnershipEntity entity = new PlantOwnershipEntity();
        entity.map(ownership);
        entity.plantSpecies = species;
        entity.owner = owner;
        return entity;
    }

    void map(PlantOwnership ownership) {
        drynessCounter = ownership.drynessCounter();
    }

    PlantOwnership toDomain() {
        return new PlantOwnership(id, plantSpecies.toDomain(), owner.getId(), drynessCounter);
    }
}
