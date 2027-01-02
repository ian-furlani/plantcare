package si.uni.lj.fri.plantcare.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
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

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@ApplicationScoped
public class PlantService {
    private static final Pattern NUMBER = Pattern.compile("\\d+");
    private static final int DEFAULT_INTERVAL_DAYS = 7;
    /* Our Perenual API key has no access to species with this id or higher */
    private static final int FIRST_UNSUPPORTED_SPECIES_ID = 3000;
    /* Disease confidence below which we do not report a disease, and above which we treat it as certain */
    private static final double DISEASE_MIN_SCORE = 0.5;
    private static final double DISEASE_CERTAIN_SCORE = 0.9;

    @Inject
    @RestClient
    PerenualClient perenual;

    @Inject
    @RestClient
    PlantNetClient plantNet;

    @Inject
    PlantSpeciesDao species;

    @Inject
    PlantOwnershipDao ownerships;

    @Transactional
    public void deletePlant(UUID userId, UUID plantOwnershipId) {
        ownerships.delete(findOwned(userId, plantOwnershipId).id());
    }

    public PlantSpecies identifyPlant(byte[] image) {
        PlantNetIdentifyResponse response = callPlantNet(() -> plantNet.identify(image), "Plant could not be identified");
        if (response.results() == null || response.results().isEmpty()) {
            throw new NoSuchElementException("Plant could not be identified");
        }
        String scientificName = response.results().getFirst().species().scientificNameWithoutAuthor();
        // Perenual does not know every PlantNet name (e.g. hybrids like "Rosa × odorata"),
        // so fall back to the name without the hybrid sign and then to the genus alone.
        String withoutHybridSign = scientificName.replace("× ", "");
        String genus = withoutHybridSign.split(" ")[0];
        return Stream.of(scientificName, withoutHybridSign, genus)
                .distinct()
                .map(this::searchSpecies)
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No species found for: " + scientificName));
    }

    /* Check the plant's health from an image of it. PlantNet only returns the most probable diseases, not severity. */
    public PlantStatus checkupPlant(byte[] image) {
        PlantNetDiseaseResponse response = callPlantNet(() -> plantNet.identifyDisease(image),
                "No plant could be recognised in the image");
        if (response.results() == null || response.results().isEmpty()) {
            return new PlantStatus(UUID.randomUUID(), "No disease was identified", null, null,
                    "Plant looks healthy", "No action needed", PlantCondition.GOOD);
        }
        PlantNetDiseaseResponse.Result top = response.results().getFirst();
        String disease = top.description() == null ? top.name() : top.description();
        long percent = Math.round(top.score() * 100);
        if (top.score() < DISEASE_MIN_SCORE) {
            return new PlantStatus(UUID.randomUUID(),
                    "Most similar disease: " + disease + " (" + percent + "% confidence), too low to be sure",
                    null, null, "No disease identified with enough confidence", "Check the plant again in a few days",
                    PlantCondition.GOOD);
        }
        return new PlantStatus(UUID.randomUUID(),
                "Most probable disease: " + disease + " (EPPO code " + top.name() + ", " + percent + "% confidence)",
                null, null, "Plant is probably affected by " + disease,
                "Isolate the plant, remove the affected parts and treat it against " + disease,
                top.score() >= DISEASE_CERTAIN_SCORE ? PlantCondition.CRITICAL : PlantCondition.BAD);
    }

    public PlantSpecies findPlant(String name) {
        return searchSpecies(name)
                .orElseThrow(() -> new NoSuchElementException("No species found for: " + name));
    }

    private Optional<PlantSpecies> searchSpecies(String name) {
        PerenualSpeciesList list = call(() -> perenual.search(name));
        if (list.data() == null || list.data().isEmpty()) {
            return Optional.empty();
        }
        int speciesId = list.data().getFirst().id();
        if (speciesId >= FIRST_UNSUPPORTED_SPECIES_ID) {
            // Asking for the details would only be answered with 429
            throw new UnsupportedPlantException(name);
        }
        PerenualSpeciesDetails details = call(() -> perenual.details(speciesId));
        return Optional.of(toPlantSpecies(details));
    }

    @Transactional
    public UserPlant addPlantToCollection(UUID userId, PlantSpecies plantSpecies, PlantLocation location) {
        PlantSpecies savedSpecies = species.getByPerenualSpeciesId(plantSpecies.perenualSpeciesId())
                // Create species in DB if it doesn't exist
                .orElseGet(() -> species.create(plantSpecies));

        // Create entry in ownership DB that links the plant species to the user
        PlantOwnership ownership = ownerships.create(new PlantOwnership(null, savedSpecies, userId, 0, location.latitude(), location.longitude()));
        return toUserPlant(ownership);
    }

    /* Add plant to user's collection from an image of the plant */
    @Transactional
    public UserPlant addPlantToCollection(UUID userId, byte[] image, PlantLocation location) {
        return addPlantToCollection(userId, identifyPlant(image), location);
    }

    @Transactional
    public UserPlant updatePlantLocation(UUID userId, UUID plantOwnershipId, PlantLocation location) {
        PlantOwnership current = findOwned(userId, plantOwnershipId);
        PlantOwnership moved = new PlantOwnership(current.id(), current.plantSpecies(), current.ownerId(),
                current.drynessCounter(), location.latitude(), location.longitude());
        ownerships.update(moved);
        return toUserPlant(moved);
    }

    /* List all plants a user owns */
    @Transactional
    public ArrayList<UserPlant> listPlants(UUID userId) {
        ArrayList<UserPlant> result = new ArrayList<>();
        for (PlantOwnership ownership : ownerships.getByOwnerId(userId)) {
            result.add(toUserPlant(ownership));
        }
        return result;
    }

    /* Get a single plant from a user's collection */
    @Transactional
    public UserPlant getPlant(UUID userId, UUID plantOwnershipId) {
        return toUserPlant(findOwned(userId, plantOwnershipId));
    }

    /* Someone else's plant is reported as missing, so that its existence is not revealed */
    private PlantOwnership findOwned(UUID userId, UUID plantOwnershipId) {
        return ownerships.getById(plantOwnershipId)
                .filter(ownership -> ownership.ownerId().equals(userId))
                .orElseThrow(() -> new NoSuchElementException("Plant ownership not found: " + plantOwnershipId));
    }

    /* List all plant species stored in our DB */
    public List<PlantSpecies> listSpecies() {
        return species.getAll();
    }

    public PlantSpecies getSpecies(UUID speciesId) {
        return species.getById(speciesId)
                .orElseThrow(() -> new NoSuchElementException("Plant species not found: " + speciesId));
    }

    /* Get the plant's status */
    @Transactional
    public PlantStatus getPlantStatus(UUID userId, UUID plantOwnershipId) {
        return statusOf(findOwned(userId, plantOwnershipId));
    }

    PlantStatus statusOf(PlantOwnership ownership) {
        PlantSpecies plant = ownership.plantSpecies();
        int intervalDays = Math.max(1, toDays(plant.wateringInterval(), plant.wateringIntervalUnit()));
        int dryDays = ownership.drynessCounter();
        double ratio = (double) dryDays / intervalDays;

        PlantCondition condition;
        String message;
        String nextSteps;
        if (ratio <= 0.5) {
            condition = PlantCondition.EXCELLENT;
            message = "Plant is well watered";
            nextSteps = "No action needed";
        } else if (ratio <= 0.9) {
            condition = PlantCondition.GOOD;
            message = "Plant is doing fine";
            nextSteps = "Water within " + (intervalDays - dryDays) + " days";
        } else if (ratio <= 1.1) {
            condition = PlantCondition.FAIR;
            message = "Plant needs water now";
            nextSteps = "Water today";
        } else if (ratio <= 1.5) {
            condition = PlantCondition.BAD;
            message = "Plant is drying out";
            nextSteps = "Water immediately";
        } else {
            condition = PlantCondition.CRITICAL;
            message = "Plant is severely dried out";
            nextSteps = "Water immediately and check for damage";
        }

        return new PlantStatus(
                UUID.randomUUID(),
                "Dry for " + dryDays + " days, watering interval " + intervalDays + " days",
                ownership.id(),
                plant.id(),
                message,
                nextSteps,
                condition);
    }

    private static int toDays(int interval, WateringIntervalUnit unit) {
        return switch (unit) {
            case HOUR -> Math.max(1, interval / 24);
            case DAY -> interval;
            case WEEK -> interval * 7;
            case MONTH -> interval * 30;
        };
    }

    private static UserPlant toUserPlant(PlantOwnership ownership) {
        PlantSpecies s = ownership.plantSpecies();
        return new UserPlant(
                s.id(),
                s.perenualSpeciesId(),
                s.commonName(),
                s.scientificName(),
                s.wateringInterval(),
                s.wateringIntervalUnit().name(),
                s.indoor(),
                ownership.id(),
                ownership.ownerId(),
                ownership.drynessCounter(),
                ownership.latitude(),
                ownership.longitude());
    }

    private static PlantSpecies toPlantSpecies(PerenualSpeciesDetails d) {
        String scientificName = d.scientificName() == null || d.scientificName().isEmpty()
                ? null
                : d.scientificName().get(0);
        return new PlantSpecies(
                null,
                d.id(),
                d.commonName(),
                scientificName,
                wateringInterval(d),
                wateringUnit(d),
                Boolean.TRUE.equals(d.indoor()));
    }

    private static int wateringInterval(PerenualSpeciesDetails d) {
        var benchmark = d.wateringBenchmark();
        if (benchmark != null && benchmark.value() != null) {
            Matcher m = NUMBER.matcher(benchmark.value());
            int sum = 0;
            int count = 0;
            while (m.find()) {
                sum += Integer.parseInt(m.group());
                count++;
            }
            if (count > 0) {
                return Math.round((float) sum / count);
            }
        }
        if (d.watering() == null) {
            return DEFAULT_INTERVAL_DAYS;
        }
        return switch (d.watering().toLowerCase()) {
            case "frequent" -> 3;
            case "minimum" -> 14;
            default -> DEFAULT_INTERVAL_DAYS;
        };
    }

    /* Parse watering unit from Perenual API response */
    private static WateringIntervalUnit wateringUnit(PerenualSpeciesDetails d) {
        var benchmark = d.wateringBenchmark();
        if (benchmark != null && benchmark.unit() != null) {
            String unit = benchmark.unit().toLowerCase();
            if (unit.startsWith("week")) return WateringIntervalUnit.WEEK;
            if (unit.startsWith("month")) return WateringIntervalUnit.MONTH;
            if (unit.startsWith("hour")) return WateringIntervalUnit.HOUR;
        }
        return WateringIntervalUnit.DAY;
    }

    /* Call PlantNet, which answers 404 when it finds nothing in the image and 400 when the image is invalid */
    private static <T> T callPlantNet(java.util.function.Supplier<T> request, String notFoundMessage) {
        try {
            return call(request);
        } catch (ExternalApiException e) {
            if (e.status() == 404) {
                throw new NoSuchElementException(notFoundMessage);
            }
            if (e.status() == 400) {
                throw new NoSuchElementException("The image could not be processed");
            }
            throw e;
        }
    }

    /* Call HTTP request */
    private static <T> T call(java.util.function.Supplier<T> request) {
        try {
            return request.get();
        } catch (WebApplicationException e) {
            throw new ExternalApiException(e.getResponse().getStatus(), e);
        }
    }
}
