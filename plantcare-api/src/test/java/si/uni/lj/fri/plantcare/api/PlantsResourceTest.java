package si.uni.lj.fri.plantcare.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.model.PlantStatus;
import si.uni.lj.fri.plantcare.model.PlantStatus1;
import si.uni.lj.fri.plantcare.model.UserPlant;
import si.uni.lj.fri.plantcare.services.PlantCondition;
import si.uni.lj.fri.plantcare.services.PlantService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlantsResourceTest {
    @Mock
    PlantService service;

    @Mock
    HttpHeaders headers;

    @InjectMocks
    PlantsResource resource;

    @TempDir
    Path tempDir;

    // not a valid image. doesn't matter, because PlantNet and Perenual are mocked
    private final byte[] image = {1, 2, 3};
    private final UUID userId = UUID.randomUUID();
    private final UUID speciesId = UUID.randomUUID();
    private final UUID ownershipId = UUID.randomUUID();

    private final si.uni.lj.fri.plantcare.services.UserPlant plant =
            new si.uni.lj.fri.plantcare.services.UserPlant(speciesId, 1000, "Lavender",
                    "Lavandula angustifolia", 7, "DAY", false, ownershipId, userId, 0);

    private final si.uni.lj.fri.plantcare.services.PlantStatus status =
            new si.uni.lj.fri.plantcare.services.PlantStatus(UUID.randomUUID(), "Dry for 0 days",
                    speciesId, "Plant is well watered", "No action needed", PlantCondition.EXCELLENT);

    @BeforeEach
    void setUp() {
        resource.userId = userId;
    }

    @Test
    public void testAddPlant() throws IOException {
        when(headers.getMediaType()).thenReturn(new MediaType("image", "jpeg"));
        when(service.addPlantToCollection(userId, image)).thenReturn(plant);

        UserPlant result = resource.addPlant(imageFile());

        assertEquals(ownershipId, result.getOwnershipId());
        assertEquals(UserPlant.WateringIntervalUnitEnum.DAY, result.getWateringIntervalUnit());
        assertEquals("Lavender", result.getCommonName());
    }

    @Test
    public void testAddPlantWithoutImageType() throws IOException {
        when(headers.getMediaType()).thenReturn(MediaType.APPLICATION_JSON_TYPE);
        File file = imageFile();

        ServerErrorException e = assertThrows(ServerErrorException.class, () -> resource.addPlant(file));

        assertEquals(501, e.getResponse().getStatus());
        verifyNoInteractions(service);
    }

    @Test
    public void testAddPlantNotIdentified() throws IOException {
        when(headers.getMediaType()).thenReturn(new MediaType("image", "png"));
        when(service.addPlantToCollection(userId, image)).thenThrow(new NoSuchElementException("Not identified"));
        File file = imageFile();

        assertThrows(BadRequestException.class, () -> resource.addPlant(file));
    }

    @Test
    public void testDeletePlant() {
        resource.deletePlant(ownershipId);

        verify(service).deletePlant(ownershipId);
    }

    @Test
    public void testDeleteMissingPlant() {
        doThrow(new NoSuchElementException("Missing")).when(service).deletePlant(ownershipId);

        assertThrows(NotFoundException.class, () -> resource.deletePlant(ownershipId));
    }

    @Test
    public void testFetchPlantStatus() {
        when(service.getPlantStatus(ownershipId)).thenReturn(status);

        PlantStatus result = resource.fetchPlantStatus(ownershipId);

        assertEquals(PlantStatus.ConditionEnum.EXCELLENT, result.getCondition());
        assertEquals(speciesId, result.getPlantSpeciesId());
        assertEquals("Plant is well watered", result.getMessage());
    }

    @Test
    public void testFetchStatusOfMissingPlant() {
        when(service.getPlantStatus(ownershipId)).thenThrow(new NoSuchElementException("Missing"));

        assertThrows(NotFoundException.class, () -> resource.fetchPlantStatus(ownershipId));
    }

    @Test
    public void testListPlants() {
        when(service.listPlants(userId)).thenReturn(new ArrayList<>(List.of(plant)));

        List<UserPlant> result = resource.listPlants();

        assertEquals(1, result.size());
        assertEquals(ownershipId, result.getFirst().getOwnershipId());
    }

    @Test
    public void testPlantCheckup() throws IOException {
        when(service.checkupPlant(image)).thenReturn(status);

        PlantStatus1 result = resource.requestPlantCheckup(imageFile());

        assertEquals(PlantStatus1.ConditionEnum.EXCELLENT, result.getCondition());
        assertEquals("No action needed", result.getNextSteps());
    }

    @Test
    public void testPlantCheckupWithoutPlantInImage() throws IOException {
        when(service.checkupPlant(image)).thenThrow(new NoSuchElementException("No plant"));
        File file = imageFile();

        assertThrows(BadRequestException.class, () -> resource.requestPlantCheckup(file));
    }

    private File imageFile() throws IOException {
        return Files.write(tempDir.resolve("plant.jpg"), image).toFile();
    }
}
