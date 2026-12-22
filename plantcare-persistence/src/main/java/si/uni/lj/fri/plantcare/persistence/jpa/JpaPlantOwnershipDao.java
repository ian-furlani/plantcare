package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.uni.lj.fri.plantcare.persistence.dao.PlantOwnershipDao;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaPlantOwnershipDao implements PlantOwnershipDao {

    @Inject
    PlantOwnershipPanacheRepository repo;

    @Override
    @Transactional
    public PlantOwnership create(PlantOwnership ownership) {
        PlantOwnershipEntity entity = PlantOwnershipEntity.fromDomain(
                ownership,
                repo.getSpeciesReference(ownership.plantSpecies().id()),
                repo.getOwnerReference(ownership.ownerId()));
        repo.persist(entity);
        return entity.toDomain();
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        return repo.deleteById(id);
    }

    @Override
    public Optional<PlantOwnership> getById(UUID id) {
        return repo.findByIdOptional(id).map(PlantOwnershipEntity::toDomain);
    }

    @Override
    public List<PlantOwnership> getByOwnerId(UUID ownerId) {
        return repo.findByOwnerId(ownerId).stream().map(PlantOwnershipEntity::toDomain).toList();
    }

    @Override
    public List<PlantOwnership> getAll() {
        return repo.listAll().stream().map(PlantOwnershipEntity::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean update(PlantOwnership ownership) {
        PlantOwnershipEntity entity = repo.findById(ownership.id());
        if (entity == null) {
            return false;
        }
        entity.map(ownership);
        return true;
    }
}
