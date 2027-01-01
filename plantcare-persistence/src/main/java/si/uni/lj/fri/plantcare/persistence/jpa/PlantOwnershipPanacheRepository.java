package si.uni.lj.fri.plantcare.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PlantOwnershipPanacheRepository implements PanacheRepositoryBase<PlantOwnershipEntity, UUID> {

    @Inject
    EntityManager em;

    public List<PlantOwnershipEntity> findByOwnerId(UUID ownerId) {
        return list("ownerId", ownerId);
    }

    public PlantSpeciesEntity getSpeciesReference(UUID speciesId) {
        return em.getReference(PlantSpeciesEntity.class, speciesId);
    }
}
