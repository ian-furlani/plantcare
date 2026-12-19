package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.*;

import java.util.UUID;

/*
Vmesna tabela za mnogo-mnogo relacijo
 */
@Entity
@Table(name = "plant_ownership")
public class PlantOwnership {
    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "plant_species_id", nullable = false)
    private PlantSpeciesEntity plantSpecies;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @Column(name = "dryness_counter", nullable = false)
    private Integer drynessCounter;
}
