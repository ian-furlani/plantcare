package si.uni.lj.fri.plantcare.persistence.jpa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JpaPlantOwnershipDaoTest {
    @Mock
    PlantOwnershipPanacheRepository repo;

    @InjectMocks
    JpaPlantOwnershipDao dao;

    private final UUID testOwnershipId = UUID.randomUUID();
    private final UUID testPlantSpeciesId = UUID.randomUUID();
    private final UUID testOwnerId = UUID.randomUUID();

    private final PlantSpecies testPlantSpecies = new PlantSpecies(
            testPlantSpeciesId,
            1000,
            "Lavender",
            "Lavandula angustifolia",
            7,
            WateringIntervalUnit.DAY,
            false
            );
    
    private final PlantOwnership testOwnership = new PlantOwnership(null, testPlantSpecies, testOwnerId, 0,
            new BigDecimal("46.050000"), new BigDecimal("14.468000"));

    private final PlantSpeciesEntity testSpeciesEntity = PlantSpeciesEntity.fromDomain(testPlantSpecies);

    private PlantOwnershipEntity testEntity() {
        return PlantOwnershipEntity.fromDomain(testOwnership, testSpeciesEntity);
    }

    @Test
    public void testAddPlantOwnership() {
        when(repo.getSpeciesReference(testPlantSpeciesId)).thenReturn(testSpeciesEntity);

        PlantOwnership newOwnership = dao.create(testOwnership);

        ArgumentCaptor<PlantOwnershipEntity> entity = ArgumentCaptor.forClass(PlantOwnershipEntity.class);
        verify(repo).persist(entity.capture());
        assertEquals(testOwnership, entity.getValue().toDomain());
        assertEquals(testOwnership, newOwnership);
    }

    @Test
    public void testDeletePlantOwnership() {
        when(repo.deleteById(testOwnershipId)).thenReturn(true);
        boolean result = dao.delete(testOwnershipId);
        assertTrue(result);
    }

    @Test
    public void testFindById() {
        when(repo.findByIdOptional(testOwnershipId)).thenReturn(Optional.of(testEntity()));

        Optional<PlantOwnership> ownership = dao.getById(testOwnershipId);
        assertEquals(Optional.of(testOwnership), ownership);
    }

    @Test
    public void testGetByOwnerId() {
        when(repo.findByOwnerId(testOwnerId)).thenReturn(List.of(testEntity()));

        List<PlantOwnership> ownerships = dao.getByOwnerId(testOwnerId);
        assertEquals(List.of(testOwnership), ownerships);
    }

    @Test
    public void getAll() {
        when(repo.listAll()).thenReturn(List.of(testEntity()));

        List<PlantOwnership> ownerships = dao.getAll();
        assertEquals(List.of(testOwnership), ownerships);
    }

    @Test
    public void testUpdate() {
        PlantOwnershipEntity entity = testEntity();
        when(repo.findById(testOwnershipId)).thenReturn(entity);

        boolean result = dao.update(new PlantOwnership(testOwnershipId, testPlantSpecies, testOwnerId, 5,
                new BigDecimal("45.548000"), new BigDecimal("13.730000")));
        assertTrue(result);
        assertEquals(5, entity.toDomain().drynessCounter());
        assertEquals(new BigDecimal("45.548000"), entity.toDomain().latitude());
        assertEquals(new BigDecimal("13.730000"), entity.toDomain().longitude());
    }

    @Test
    public void testUpdateMissing() {
        when(repo.findById(testOwnershipId)).thenReturn(null);

        boolean result = dao.update(new PlantOwnership(testOwnershipId, testPlantSpecies, testOwnerId, 5,
                new BigDecimal("46.050000"), new BigDecimal("14.468000")));
        assertFalse(result);
    }
}
