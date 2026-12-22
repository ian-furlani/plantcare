package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.uni.lj.fri.plantcare.persistence.dao.PlantSpeciesDao;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaPlantSpeciesDao implements PlantSpeciesDao {

    @Inject
    PlantSpeciesPanacheRepository repo;

    @Override
    @Transactional
    public PlantSpecies create(PlantSpecies species) {
        PlantSpeciesEntity entity = PlantSpeciesEntity.fromDomain(species);
        repo.persist(entity);
        return entity.toDomain();
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        return repo.deleteById(id);
    }

    @Override
    public Optional<PlantSpecies> getById(UUID id) {
        return repo.findByIdOptional(id).map(PlantSpeciesEntity::toDomain);
    }

    @Override
    public Optional<PlantSpecies> getByPerenualSpeciesId(Integer perenualSpeciesId) {
        return repo.findByPerenualSpeciesId(perenualSpeciesId).map(PlantSpeciesEntity::toDomain);
    }

    @Override
    public List<PlantSpecies> getAll() {
        return repo.listAll().stream().map(PlantSpeciesEntity::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean update(PlantSpecies species) {
        PlantSpeciesEntity entity = repo.findById(species.id());
        if (entity == null) {
            return false;
        }
        entity.map(species);
        return true;
    }
}
