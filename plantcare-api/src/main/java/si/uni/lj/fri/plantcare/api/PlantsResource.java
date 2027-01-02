package si.uni.lj.fri.plantcare.api;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import si.uni.lj.fri.plantcare.model.PlantOwnership;
import si.uni.lj.fri.plantcare.model.PlantSpecies;
import si.uni.lj.fri.plantcare.model.PlantStatus;
import si.uni.lj.fri.plantcare.persistence.model.PlantLocation;
import si.uni.lj.fri.plantcare.services.PlantService;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;

@Authenticated
public class PlantsResource implements PlantsApi {
    @Inject
    PlantService plantService;

    @Inject
    JsonWebToken jwt;

    @Context
    HttpHeaders headers;

    @Override
    public PlantOwnership addPlant(File body, BigDecimal latitude, BigDecimal longitude) {
        MediaType type = headers.getMediaType();
        if (type == null || !"image".equalsIgnoreCase(type.getType())) {
            throw new ServerErrorException(Response.Status.NOT_IMPLEMENTED);
        }
        if ((latitude == null) != (longitude == null)) {
            throw new BadRequestException("Latitude and longitude must be provided together");
        }
        try {
            return toModel(plantService.addPlantToCollection(userId(), Files.readAllBytes(body.toPath()), new PlantLocation(latitude, longitude)));
        } catch (NoSuchElementException e) {
            org.jboss.logging.Logger.getLogger(PlantsResource.class).warn(e.getMessage());
            throw new BadRequestException(e.getMessage(), e);
        } catch (IOException e) {
            org.jboss.logging.Logger.getLogger(PlantsResource.class).warn(e.getMessage());
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void deletePlant(UUID plantOwnershipId) {
        try {
            plantService.deletePlant(userId(), plantOwnershipId);
        }
        catch (NoSuchElementException e) {
            org.jboss.logging.Logger.getLogger(PlantsResource.class).warn(e.getMessage());
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public PlantOwnership fetchPlantData(UUID plantOwnershipId) {
        try {
            return toModel(plantService.getPlant(userId(), plantOwnershipId));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public PlantOwnership updatePlantLocation(UUID plantOwnershipId,
                                              si.uni.lj.fri.plantcare.model.PlantLocation plantLocation) {
        try {
            return toModel(plantService.updatePlantLocation(userId(), plantOwnershipId,
                    new PlantLocation(plantLocation.getLatitude(), plantLocation.getLongitude())));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public List<PlantSpecies> getAllPlantSpecies() {
        return plantService.listSpecies().stream()
                .map(PlantsResource::toModel)
                .toList();
    }

    @Override
    public PlantSpecies getPlantSpecies(UUID plantSpeciesId) {
        try {
            return toModel(plantService.getSpecies(plantSpeciesId));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public PlantStatus fetchPlantStatus(UUID plantOwnershipId) {
        try {
            return toModel(plantService.getPlantStatus(userId(), plantOwnershipId));
        } catch (NoSuchElementException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public List<PlantOwnership> listPlants() {
        return plantService.listPlants(userId()).stream()
                .map(PlantsResource::toModel)
                .toList();
    }

    @Override
    public PlantStatus requestPlantCheckup(File body) {
        try {
            return toModel(plantService.checkupPlant(Files.readAllBytes(body.toPath())));
        } catch (NoSuchElementException e) {
            throw new BadRequestException(e.getMessage(), e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The Keycloak user who sent the request */
    private UUID userId() {
        return UUID.fromString(jwt.getSubject());
    }

    private static PlantSpecies toModel(si.uni.lj.fri.plantcare.persistence.model.PlantSpecies species) {
        return new PlantSpecies(
                species.id(),
                species.perenualSpeciesId(),
                species.wateringInterval(),
                PlantSpecies.WateringIntervalUnitEnum.fromValue(
                        species.wateringIntervalUnit().name().toLowerCase(Locale.ROOT)),
                species.scientificName(),
                species.indoor()
        ).commonName(species.commonName());
    }

    private static PlantOwnership toModel(si.uni.lj.fri.plantcare.services.UserPlant plant) {
        return new PlantOwnership(
                plant.id(),
                plant.perenualSpeciesId(),
                plant.wateringInterval(),
                PlantOwnership.WateringIntervalUnitEnum.fromValue(plant.wateringIntervalUnit().toLowerCase(Locale.ROOT)),
                plant.scientificName(),
                plant.indoor(),
                plant.ownershipId(),
                plant.ownerId(),
                plant.drynessCounter()
        ).commonName(plant.commonName())
                .latitude(plant.latitude())
                .longitude(plant.longitude());
    }

    private static PlantStatus toModel(si.uni.lj.fri.plantcare.services.PlantStatus status) {
        return new PlantStatus(
                status.statusId(),
                status.description(),
                status.nextSteps(),
                PlantStatus.ConditionEnum.valueOf(status.plantCondition().name())
        ).plantOwnershipId(status.plantOwnershipId())
                .plantSpeciesId(status.plantSpeciesId())
                .message(status.message());
    }
}
