package si.uni.lj.fri.plantcare.services;

import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.persistence.dao.PlantOwnershipDao;
import si.uni.lj.fri.plantcare.persistence.dao.PlantSpeciesDao;
import si.uni.lj.fri.plantcare.persistence.model.PlantLocation;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesDetails;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesList;
import si.uni.lj.fri.plantcare.services.external.PlantNetDiseaseResponse;
import si.uni.lj.fri.plantcare.services.external.PlantNetIdentifyResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlantServiceTest {
    @Mock
    PlantSpeciesDao species;

    @Mock
    PlantOwnershipDao ownerships;

    @Mock
    PerenualClient perenual;

    @Mock
    PlantNetClient plantNet;

    @InjectMocks
    PlantService service;

    private final byte[] image = {1, 2, 3};
    private final UUID userId = UUID.randomUUID();
    private final UUID ownershipId = UUID.randomUUID();
    private final PlantSpecies lavender = new PlantSpecies(UUID.randomUUID(), 1000, "Lavender",
            "Lavandula angustifolia", 7, WateringIntervalUnit.DAY, false);
    private final PlantOwnership ownership = new PlantOwnership(ownershipId, lavender, userId, 0,
            new BigDecimal("46.050000"), new BigDecimal("14.468000"));
    private final PlantLocation location = new PlantLocation(
            new BigDecimal("46.05"), new BigDecimal("14.4680004"));


    @Test
    public void testDeletePlant() {
        mockOwnership(lavender, 0);

        service.deletePlant(userId, ownershipId);

        verify(ownerships).delete(ownershipId);
    }

    @Test
    public void testDeleteMissingPlant() {
        when(ownerships.getById(ownershipId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.deletePlant(userId, ownershipId));
    }


    @Test
    public void testAddPlantReusesExistingSpecies() {
        when(species.getByPerenualSpeciesId(1000)).thenReturn(Optional.of(lavender));
        when(ownerships.create(any())).thenReturn(ownership);

        UserPlant plant = service.addPlantToCollection(userId, lavender, location);

        assertEquals(ownershipId, plant.ownershipId());
        assertEquals(userId, plant.ownerId());
        assertEquals("DAY", plant.wateringIntervalUnit());
        verify(species, never()).create(any());
        ArgumentCaptor<PlantOwnership> created = ArgumentCaptor.forClass(PlantOwnership.class);
        verify(ownerships).create(created.capture());
        assertEquals(new PlantOwnership(null, lavender, userId, 0,
                new BigDecimal("46.050000"), new BigDecimal("14.468000")), created.getValue());
    }

    @Test
    public void testAddPlantWithoutLocation() {
        when(species.getByPerenualSpeciesId(1000)).thenReturn(Optional.of(lavender));
        when(ownerships.create(any())).thenReturn(ownership);

        service.addPlantToCollection(userId, lavender, new PlantLocation(null, null));

        ArgumentCaptor<PlantOwnership> created = ArgumentCaptor.forClass(PlantOwnership.class);
        verify(ownerships).create(created.capture());
        assertEquals(new PlantOwnership(null, lavender, userId, 0, null, null), created.getValue());
    }

    @Test
    public void testAddPlantCreatesMissingSpecies() {
        when(species.getByPerenualSpeciesId(1000)).thenReturn(Optional.empty());
        when(species.create(lavender)).thenReturn(lavender);
        when(ownerships.create(any())).thenReturn(ownership);

        UserPlant plant = service.addPlantToCollection(userId, lavender, location);

        assertEquals(lavender.id(), plant.id());
        verify(species).create(lavender);
    }

    @Test
    public void testAddPlantFromImage() {
        mockIdentification("Lavandula angustifolia");
        mockSearch("Lavandula angustifolia", 42);
        when(perenual.details(42)).thenReturn(details("Average", null));
        when(species.getByPerenualSpeciesId(42)).thenReturn(Optional.of(lavender));
        when(ownerships.create(any())).thenReturn(ownership);

        assertEquals(ownershipId, service.addPlantToCollection(userId, image, location).ownershipId());
    }

    @Test
    public void testUpdatePlantLocation() {
        mockOwnership(lavender, 4);

        UserPlant plant = service.updatePlantLocation(userId, ownershipId,
                new PlantLocation(new BigDecimal("45.548"), new BigDecimal("13.7300004")));

        PlantOwnership moved = new PlantOwnership(ownershipId, lavender, userId, 4,
                new BigDecimal("45.548000"), new BigDecimal("13.730000"));
        verify(ownerships).update(moved);
        assertEquals(moved.latitude(), plant.latitude());
        assertEquals(moved.longitude(), plant.longitude());
    }

    @Test
    public void testUpdateLocationOfOtherUsersPlant() {
        mockOwnership(lavender, 0);

        assertThrows(NoSuchElementException.class,
                () -> service.updatePlantLocation(UUID.randomUUID(), ownershipId, location));
        verify(ownerships, never()).update(any());
    }

    @Test
    public void testListPlants() {
        when(ownerships.getByOwnerId(userId)).thenReturn(List.of(ownership));

        List<UserPlant> plants = service.listPlants(userId);

        assertEquals(1, plants.size());
        assertEquals(ownershipId, plants.getFirst().ownershipId());
        assertEquals("Lavender", plants.getFirst().commonName());
    }

    @Test
    public void testOtherUsersPlantIsNotAccessible() {
        mockOwnership(lavender, 0);
        UUID stranger = UUID.randomUUID();

        assertThrows(NoSuchElementException.class, () -> service.getPlant(stranger, ownershipId));
        assertThrows(NoSuchElementException.class, () -> service.getPlantStatus(stranger, ownershipId));
        assertThrows(NoSuchElementException.class, () -> service.deletePlant(stranger, ownershipId));
        verify(ownerships, never()).delete(any());
    }

    @ParameterizedTest
    @CsvSource({
            "0, EXCELLENT", "5, EXCELLENT",
            "6, GOOD", "9, GOOD",
            "10, FAIR", "11, FAIR",
            "12, BAD", "15, BAD",
            "16, CRITICAL"
    })
    public void testPlantStatus(int dryDays, PlantCondition expected) {
        PlantSpecies tenDays = speciesWithInterval(10, WateringIntervalUnit.DAY);
        mockOwnership(tenDays, dryDays);

        PlantStatus status = service.getPlantStatus(userId, ownershipId);

        assertEquals(expected, status.plantCondition());
        assertEquals(tenDays.id(), status.plantSpeciesId());
    }

    @ParameterizedTest
    @CsvSource({"48, HOUR, 2", "5, HOUR, 1", "3, DAY, 3", "2, WEEK, 14", "1, MONTH, 30"})
    public void testPlantStatusConvertsIntervalToDays(int interval, WateringIntervalUnit unit, int days) {
        mockOwnership(speciesWithInterval(interval, unit), 0);

        assertEquals("Dry for 0 days, watering interval " + days + " days",
                service.getPlantStatus(userId, ownershipId).description());
    }

    @Test
    public void testPlantStatusMissingPlant() {
        when(ownerships.getById(ownershipId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getPlantStatus(userId, ownershipId));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "Average, 5-7, days, 6, DAY",
            "Average, 1-2, weeks, 2, WEEK",
            "Average, 1, month, 1, MONTH",
            "Average, 12, hours, 12, HOUR",
            "Frequent, null, null, 3, DAY",
            "Minimum, null, null, 14, DAY",
            "Average, null, null, 7, DAY",
            "null, null, null, 7, DAY"
    })
    public void testFindPlantWateringInterval(String watering, String value, String unit,
                                              int expectedInterval, WateringIntervalUnit expectedUnit) {
        mockSearch("Lavender", 42);
        var benchmark = value == null ? null : new PerenualSpeciesDetails.WateringBenchmark(value, unit);
        when(perenual.details(42)).thenReturn(details(watering, benchmark));

        PlantSpecies found = service.findPlant("Lavender");

        assertEquals(expectedInterval, found.wateringInterval());
        assertEquals(expectedUnit, found.wateringIntervalUnit());
    }

    @Test
    public void testFindPlantNoResult() {
        when(perenual.search("Unknown")).thenReturn(new PerenualSpeciesList(List.of()));

        assertThrows(NoSuchElementException.class, () -> service.findPlant("Unknown"));
    }

    @Test
    public void testFindPlantUnsupportedSpecies() {
        mockSearch("Rare", 3000);

        assertThrows(UnsupportedPlantException.class, () -> service.findPlant("Rare"));
        verify(perenual, never()).details(anyInt());
    }

    @Test
    public void testFindPlantExternalError() {
        when(perenual.search("Lavender")).thenThrow(new WebApplicationException(500));

        ExternalApiException e = assertThrows(ExternalApiException.class, () -> service.findPlant("Lavender"));
        assertEquals(500, e.status());
    }

    @Test
    public void testIdentifyHybridFallsBackToGenus() {
        mockIdentification("Rosa × odorata");
        when(perenual.search("Rosa × odorata")).thenReturn(new PerenualSpeciesList(List.of()));
        when(perenual.search("Rosa odorata")).thenReturn(new PerenualSpeciesList(List.of()));
        mockSearch("Rosa", 42);
        when(perenual.details(42)).thenReturn(details("Average", null));

        assertEquals(42, service.identifyPlant(image).perenualSpeciesId());
    }

    @Test
    public void testIdentifyNoResults() {
        when(plantNet.identify(image)).thenReturn(new PlantNetIdentifyResponse(null, List.of()));

        assertThrows(NoSuchElementException.class, () -> service.identifyPlant(image));
    }

    @ParameterizedTest
    @CsvSource({"404", "400"})
    public void testIdentifyRejectedImage(int httpStatus) {
        when(plantNet.identify(image)).thenThrow(new WebApplicationException(httpStatus));

        assertThrows(NoSuchElementException.class, () -> service.identifyPlant(image));
    }

    @Test
    public void testIdentifyExternalError() {
        when(plantNet.identify(image)).thenThrow(new WebApplicationException(500));

        assertThrows(ExternalApiException.class, () -> service.identifyPlant(image));
    }

    @Test
    public void testCheckupHealthyPlant() {
        when(plantNet.identifyDisease(image)).thenReturn(new PlantNetDiseaseResponse(List.of()));

        assertEquals(PlantCondition.GOOD, service.checkupPlant(image).plantCondition());
    }

    @ParameterizedTest
    @CsvSource({"0.49, GOOD", "0.5, BAD", "0.89, BAD", "0.9, CRITICAL"})
    public void testCheckupDiseaseConfidence(double score, PlantCondition expected) {
        when(plantNet.identifyDisease(image)).thenReturn(new PlantNetDiseaseResponse(
                List.of(new PlantNetDiseaseResponse.Result("CODE", score, "Leaf rust"))));

        assertEquals(expected, service.checkupPlant(image).plantCondition());
    }

    private void mockOwnership(PlantSpecies plant, int dryDays) {
        when(ownerships.getById(ownershipId))
                .thenReturn(Optional.of(new PlantOwnership(ownershipId, plant, userId, dryDays,
                        new BigDecimal("46.050000"), new BigDecimal("14.468000"))));
    }

    private void mockIdentification(String scientificName) {
        var match = new PlantNetIdentifyResponse.Species(scientificName, scientificName, List.of());
        when(plantNet.identify(image)).thenReturn(new PlantNetIdentifyResponse(
                scientificName, List.of(new PlantNetIdentifyResponse.Result(0.9, match))));
    }

    private void mockSearch(String name, int speciesId) {
        when(perenual.search(name)).thenReturn(new PerenualSpeciesList(
                List.of(new PerenualSpeciesList.Item(speciesId, name, List.of(name), null))));
    }

    private static PlantSpecies speciesWithInterval(int interval, WateringIntervalUnit unit) {
        return new PlantSpecies(UUID.randomUUID(), 1000, "Lavender", "Lavandula angustifolia",
                interval, unit, false);
    }

    private static PerenualSpeciesDetails details(String watering,
                                                  PerenualSpeciesDetails.WateringBenchmark benchmark) {
        return new PerenualSpeciesDetails(42, "Lavender", List.of("Lavandula angustifolia"), false,
                watering, benchmark);
    }
}
