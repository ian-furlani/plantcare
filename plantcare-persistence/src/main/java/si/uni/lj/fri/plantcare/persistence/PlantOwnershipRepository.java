package si.uni.lj.fri.plantcare.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PlantOwnershipRepository implements PanacheRepositoryBase<PlantOwnershipEntity, UUID> {

    public List<PlantOwnershipEntity> findByOwnerId(UUID ownerId) {
        return list("owner.id", ownerId);
    }
}
