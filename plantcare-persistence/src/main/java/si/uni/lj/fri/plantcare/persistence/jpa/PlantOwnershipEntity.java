package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import si.uni.lj.fri.plantcare.persistence.model.PlantLocation;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;

import java.math.BigDecimal;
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

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "dryness_counter", nullable = false)
    private Integer drynessCounter = 0;

    @Column(name = "latitude", precision = 9, scale = PlantLocation.SCALE)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 9, scale = PlantLocation.SCALE)
    private BigDecimal longitude;

    static PlantOwnershipEntity fromDomain(PlantOwnership ownership, PlantSpeciesEntity species) {
        PlantOwnershipEntity entity = new PlantOwnershipEntity();
        entity.map(ownership);
        entity.plantSpecies = species;
        entity.ownerId = ownership.ownerId();
        return entity;
    }

    void map(PlantOwnership ownership) {
        drynessCounter = ownership.drynessCounter();
        latitude = ownership.latitude();
        longitude = ownership.longitude();
    }

    PlantOwnership toDomain() {
        return new PlantOwnership(id, plantSpecies.toDomain(), ownerId, drynessCounter, latitude, longitude);
    }
}
