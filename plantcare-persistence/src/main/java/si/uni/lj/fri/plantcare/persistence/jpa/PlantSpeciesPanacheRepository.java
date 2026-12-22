package si.uni.lj.fri.plantcare.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PlantSpeciesPanacheRepository implements PanacheRepositoryBase<PlantSpeciesEntity, UUID> {

    public Optional<PlantSpeciesEntity> findByPerenualSpeciesId(Integer perenualSpeciesId) {
        return find("perenualSpeciesId", perenualSpeciesId).firstResultOptional();
    }
}
