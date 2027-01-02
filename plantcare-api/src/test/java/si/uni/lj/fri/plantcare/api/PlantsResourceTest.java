package si.uni.lj.fri.plantcare.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.model.PlantSpecies;
import si.uni.lj.fri.plantcare.model.PlantStatus;
import si.uni.lj.fri.plantcare.model.PlantOwnership;
import si.uni.lj.fri.plantcare.persistence.model.PlantLocation;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;
import si.uni.lj.fri.plantcare.services.PlantCondition;
import si.uni.lj.fri.plantcare.services.PlantService;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlantsResourceTest {
    @Mock
    PlantService service;

    @Mock
    HttpHeaders headers;

    @Mock
    JsonWebToken jwt;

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
                    "Lavandula angustifolia", 7, "DAY", false, ownershipId, userId, 0,
                    new BigDecimal("46.050000"), new BigDecimal("14.468000"));

    private final si.uni.lj.fri.plantcare.services.PlantStatus status =
            new si.uni.lj.fri.plantcare.services.PlantStatus(UUID.randomUUID(), "Dry for 0 days",
                    ownershipId, speciesId, "Plant is well watered", "No action needed", PlantCondition.EXCELLENT);

    private final si.uni.lj.fri.plantcare.persistence.model.PlantSpecies species =
            new si.uni.lj.fri.plantcare.persistence.model.PlantSpecies(speciesId, 1000, "Lavender",
                    "Lavandula angustifolia", 7, WateringIntervalUnit.DAY, false);

    private final PlantLocation location = new PlantLocation(
            new BigDecimal("46.050000"), new BigDecimal("14.468000"));

    @BeforeEach
    void setUp() {
        lenient().when(jwt.getSubject()).thenReturn(userId.toString());
    }

    @Test
    public void testAddPlant() throws IOException {
        when(headers.getMediaType()).thenReturn(new MediaType("image", "jpeg"));
        when(service.addPlantToCollection(userId, image, location)).thenReturn(plant);

        PlantOwnership result = resource.addPlant(imageFile(), location.latitude(), location.longitude());

        assertEquals(ownershipId, result.getOwnershipId());
        assertEquals(PlantOwnership.WateringIntervalUnitEnum.DAY, result.getWateringIntervalUnit());
        assertEquals("Lavender", result.getCommonName());
        assertEquals(new BigDecimal("46.050000"), result.getLatitude());
        assertEquals(new BigDecimal("14.468000"), result.getLongitude());
    }

    @Test
    public void testAddPlantWithoutImageType() throws IOException {
        when(headers.getMediaType()).thenReturn(MediaType.APPLICATION_JSON_TYPE);
        File file = imageFile();

        ServerErrorException e = assertThrows(ServerErrorException.class, () -> resource.addPlant(file, location.latitude(), location.longitude()));

        assertEquals(501, e.getResponse().getStatus());
        verifyNoInteractions(service);
    }

    @Test
    public void testAddPlantWithHalfALocation() throws IOException {
        when(headers.getMediaType()).thenReturn(new MediaType("image", "jpeg"));
        File file = imageFile();

        assertThrows(BadRequestException.class, () -> resource.addPlant(file, location.latitude(), null));
        assertThrows(BadRequestException.class, () -> resource.addPlant(file, null, location.longitude()));
        verifyNoInteractions(service);
    }

    @Test
    public void testAddPlantNotIdentified() throws IOException {
        when(headers.getMediaType()).thenReturn(new MediaType("image", "png"));
        when(service.addPlantToCollection(userId, image, location)).thenThrow(new NoSuchElementException("Not identified"));
        File file = imageFile();

        assertThrows(BadRequestException.class, () -> resource.addPlant(file, location.latitude(), location.longitude()));
    }

    @Test
    public void testDeletePlant() {
        resource.deletePlant(ownershipId);

        verify(service).deletePlant(userId, ownershipId);
    }

    @Test
    public void testDeleteMissingPlant() {
        doThrow(new NoSuchElementException("Missing")).when(service).deletePlant(userId, ownershipId);

        assertThrows(NotFoundException.class, () -> resource.deletePlant(ownershipId));
    }

    @Test
    public void testFetchPlantStatus() {
        when(service.getPlantStatus(userId, ownershipId)).thenReturn(status);

        PlantStatus result = resource.fetchPlantStatus(ownershipId);

        assertEquals(PlantStatus.ConditionEnum.EXCELLENT, result.getCondition());
        assertEquals(speciesId, result.getPlantSpeciesId());
        assertEquals(ownershipId, result.getPlantOwnershipId());
        assertEquals("Plant is well watered", result.getMessage());
    }

    @Test
    public void testFetchStatusOfMissingPlant() {
        when(service.getPlantStatus(userId, ownershipId)).thenThrow(new NoSuchElementException("Missing"));

        assertThrows(NotFoundException.class, () -> resource.fetchPlantStatus(ownershipId));
    }

    @Test
    public void testListPlants() {
        when(service.listPlants(userId)).thenReturn(new ArrayList<>(List.of(plant)));

        List<PlantOwnership> result = resource.listPlants();

        assertEquals(1, result.size());
        assertEquals(ownershipId, result.getFirst().getOwnershipId());
    }

    @Test
    public void testUpdatePlantLocation() {
        when(service.updatePlantLocation(userId, ownershipId, location)).thenReturn(plant);

        PlantOwnership result = resource.updatePlantLocation(ownershipId,
                new si.uni.lj.fri.plantcare.model.PlantLocation(location.latitude(), location.longitude()));

        assertEquals(location.latitude(), result.getLatitude());
        assertEquals(location.longitude(), result.getLongitude());
    }

    @Test
    public void testUpdateLocationOfMissingPlant() {
        when(service.updatePlantLocation(userId, ownershipId, location))
                .thenThrow(new NoSuchElementException("Missing"));
        var body = new si.uni.lj.fri.plantcare.model.PlantLocation(location.latitude(), location.longitude());

        assertThrows(NotFoundException.class, () -> resource.updatePlantLocation(ownershipId, body));
    }

    @Test
    public void testFetchPlantData() {
        when(service.getPlant(userId, ownershipId)).thenReturn(plant);

        PlantOwnership result = resource.fetchPlantData(ownershipId);

        assertEquals(ownershipId, result.getOwnershipId());
        assertEquals(speciesId, result.getPlantSpeciesId());
    }

    @Test
    public void testFetchPlantDataWithoutLocation() {
        when(service.getPlant(userId, ownershipId)).thenReturn(
                new si.uni.lj.fri.plantcare.services.UserPlant(speciesId, 1000, "Lavender",
                        "Lavandula angustifolia", 7, "DAY", false, ownershipId, userId, 0, null, null));

        PlantOwnership result = resource.fetchPlantData(ownershipId);

        assertNull(result.getLatitude());
        assertNull(result.getLongitude());
    }

    @Test
    public void testFetchDataOfMissingPlant() {
        when(service.getPlant(userId, ownershipId)).thenThrow(new NoSuchElementException("Missing"));

        assertThrows(NotFoundException.class, () -> resource.fetchPlantData(ownershipId));
    }

    @Test
    public void testGetAllPlantSpecies() {
        when(service.listSpecies()).thenReturn(List.of(species));

        List<PlantSpecies> result = resource.getAllPlantSpecies();

        assertEquals(1, result.size());
        assertEquals(PlantSpecies.WateringIntervalUnitEnum.DAY, result.getFirst().getWateringIntervalUnit());
    }

    @Test
    public void testGetPlantSpecies() {
        when(service.getSpecies(speciesId)).thenReturn(species);

        assertEquals("Lavender", resource.getPlantSpecies(speciesId).getCommonName());
    }

    @Test
    public void testGetMissingPlantSpecies() {
        when(service.getSpecies(speciesId)).thenThrow(new NoSuchElementException("Missing"));

        assertThrows(NotFoundException.class, () -> resource.getPlantSpecies(speciesId));
    }

    @Test
    public void testPlantCheckup() throws IOException {
        when(service.checkupPlant(image)).thenReturn(status);

        PlantStatus result = resource.requestPlantCheckup(imageFile());

        assertEquals(PlantStatus.ConditionEnum.EXCELLENT, result.getCondition());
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
