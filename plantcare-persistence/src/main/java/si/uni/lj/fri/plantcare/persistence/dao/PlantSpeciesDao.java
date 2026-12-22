package si.uni.lj.fri.plantcare.persistence.dao;

import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlantSpeciesDao {

    PlantSpecies create(PlantSpecies species);

    boolean delete(UUID id);

    Optional<PlantSpecies> getById(UUID id);

    Optional<PlantSpecies> getByPerenualSpeciesId(Integer perenualSpeciesId);

    List<PlantSpecies> getAll();

    boolean update(PlantSpecies species);
}
