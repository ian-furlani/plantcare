package si.uni.lj.fri.plantcare.persistence.dao;

import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlantOwnershipDao {

    PlantOwnership create(PlantOwnership ownership);

    boolean delete(UUID id);

    Optional<PlantOwnership> getById(UUID id);

    List<PlantOwnership> getByOwnerId(UUID ownerId);

    List<PlantOwnership> getAll();

    boolean update(PlantOwnership ownership);
}
