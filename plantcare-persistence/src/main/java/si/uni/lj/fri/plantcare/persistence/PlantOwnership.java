package si.uni.lj.fri.plantcare.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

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
    private PlantEntity plant;

    @ManyToOne
    private UserEntity owner;
}
