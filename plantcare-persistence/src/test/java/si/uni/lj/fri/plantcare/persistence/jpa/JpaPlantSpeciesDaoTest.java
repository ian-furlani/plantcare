package si.uni.lj.fri.plantcare.persistence.jpa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JpaPlantSpeciesDaoTest {
    @Mock
    PlantSpeciesPanacheRepository repo;

    @InjectMocks
    JpaPlantSpeciesDao dao;

    private final UUID testPlantSpeciesId = UUID.randomUUID();
    private final int testPerenualSpeciesId = 1000;

    // Example Lavender plant, not true data
    private final PlantSpecies testPlantSpecies = new PlantSpecies(
            testPlantSpeciesId,
            testPerenualSpeciesId,
            "Lavender",
            "Lavandula angustifolia",
            7,
            WateringIntervalUnit.DAY,
            false
            );

    @Test
    public void testAddPlantSpecies() {
        PlantSpecies newPlantSpecies = dao.create(testPlantSpecies);

        ArgumentCaptor<PlantSpeciesEntity> entity = ArgumentCaptor.forClass(PlantSpeciesEntity.class);
        verify(repo).persist(entity.capture());
        assertEquals(testPlantSpecies, entity.getValue().toDomain());
        assertEquals(testPlantSpecies, newPlantSpecies);
    }

    @Test
    public void testDeletePlantSpecies() {
        when(repo.deleteById(testPlantSpeciesId)).thenReturn(true);
        boolean result = dao.delete(testPlantSpeciesId);
        assertTrue(result);
    }

    @Test
    public void testFindById() {
        when(repo.findByIdOptional(testPlantSpeciesId)).thenReturn(Optional.of(PlantSpeciesEntity.fromDomain(testPlantSpecies)));
        Optional<PlantSpecies> species = dao.getById((testPlantSpeciesId));
        assertEquals(Optional.of(testPlantSpecies), species);
    }

    @Test
    public void testGetByPerenualSpeciesId() {
        when(repo.findByPerenualSpeciesId(testPerenualSpeciesId)).thenReturn(Optional.of(PlantSpeciesEntity.fromDomain(testPlantSpecies)));
        Optional<PlantSpecies> species = dao.getByPerenualSpeciesId(testPerenualSpeciesId);
        assertEquals(Optional.of(testPlantSpecies), species);
    }

    @Test
    public void getAll() {
        when(repo.listAll()).thenReturn(List.of(PlantSpeciesEntity.fromDomain(testPlantSpecies)));
        List<PlantSpecies> species = dao.getAll();
        assertEquals(List.of(testPlantSpecies), species);
        assertEquals(1, species.size());
    }

    @Test
    public void testUpdate() {
        PlantSpeciesEntity testEntity = PlantSpeciesEntity.fromDomain(testPlantSpecies);
        when(repo.findById(testPlantSpeciesId)).thenReturn(testEntity);

        PlantSpecies updatedSpecies = new PlantSpecies(testPlantSpeciesId, 1001, "Eucalyptus", "Eucalyptus globulus", 7, WateringIntervalUnit.DAY, false);

        boolean result = dao.update(updatedSpecies);
        assertTrue(result);
        assertEquals(updatedSpecies, testEntity.toDomain());
    }
}
