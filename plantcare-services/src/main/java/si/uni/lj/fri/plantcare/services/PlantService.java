package si.uni.lj.fri.plantcare.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import si.uni.lj.fri.plantcare.persistence.PlantOwnershipEntity;
import si.uni.lj.fri.plantcare.persistence.PlantOwnershipRepository;
import si.uni.lj.fri.plantcare.persistence.PlantSpeciesEntity;
import si.uni.lj.fri.plantcare.persistence.PlantSpeciesRepository;
import si.uni.lj.fri.plantcare.persistence.UserEntity;
import si.uni.lj.fri.plantcare.persistence.UserRepository;
import si.uni.lj.fri.plantcare.persistence.WateringIntervalUnit;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesDetails;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesList;
import si.uni.lj.fri.plantcare.services.external.PlantNetDiseaseResponse;
import si.uni.lj.fri.plantcare.services.external.PlantNetIdentifyResponse;

import java.util.ArrayList;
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
    UserRepository users;

    @Inject
    PlantSpeciesRepository species;

    @Inject
    PlantOwnershipRepository ownerships;

    @Transactional
    public void deletePlant(UUID plantId) {
        boolean found = ownerships.deleteById(plantId);

        if (!found) {
            throw new NoSuchElementException("Plant could not be deleted.");
        }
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
            return new PlantStatus(UUID.randomUUID(), "No disease was identified", null,
                    "Plant looks healthy", "No action needed", PlantCondition.GOOD);
        }
        PlantNetDiseaseResponse.Result top = response.results().getFirst();
        String disease = top.description() == null ? top.name() : top.description();
        long percent = Math.round(top.score() * 100);
        if (top.score() < DISEASE_MIN_SCORE) {
            return new PlantStatus(UUID.randomUUID(),
                    "Most similar disease: " + disease + " (" + percent + "% confidence), too low to be sure",
                    null, "No disease identified with enough confidence", "Check the plant again in a few days",
                    PlantCondition.GOOD);
        }
        return new PlantStatus(UUID.randomUUID(),
                "Most probable disease: " + disease + " (EPPO code " + top.name() + ", " + percent + "% confidence)",
                null, "Plant is probably affected by " + disease,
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
    public UserPlant addPlantToCollection(UUID userId, PlantSpecies plantSpecies) {
        UserEntity owner = users.findByIdOptional(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));

        PlantSpeciesEntity speciesEntity = species.findByPerenualSpeciesId(plantSpecies.perenualSpeciesId())
                // Create species in DB if it doesn't exist
                .orElseGet(() -> {
                    PlantSpeciesEntity created = toEntity(plantSpecies);
                    species.persist(created);
                    return created;
                });

        // Create entry in ownership DB that links the plant species to the user
        PlantOwnershipEntity ownership = new PlantOwnershipEntity();
        ownership.setOwner(owner);
        ownership.setPlantSpecies(speciesEntity);
        ownership.setDrynessCounter(0);
        ownerships.persist(ownership);
        return toUserPlant(ownership);
    }

    /* Add plant to user's collection from an image of the plant */
    @Transactional
    public UserPlant addPlantToCollection(UUID userId, byte[] image) {
        return addPlantToCollection(userId, identifyPlant(image));
    }

    /* List all plants a user owns */
    @Transactional
    public ArrayList<UserPlant> listPlants(UUID userId) {
        ArrayList<UserPlant> result = new ArrayList<>();
        for (PlantOwnershipEntity ownership : ownerships.findByOwnerId(userId)) {
            result.add(toUserPlant(ownership));
        }
        return result;
    }

    /* Get the plant's status */
    @Transactional
    public PlantStatus getPlantStatus(UUID plantOwnershipId) {
        PlantOwnershipEntity ownership = ownerships.findByIdOptional(plantOwnershipId)
                .orElseThrow(() -> new NoSuchElementException("Plant ownership not found: " + plantOwnershipId));

        PlantSpeciesEntity plant = ownership.getPlantSpecies();
        int intervalDays = Math.max(1, toDays(plant.getWateringInterval(), plant.getWateringIntervalUnit()));
        int dryDays = ownership.getDrynessCounter();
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
                plant.getId(),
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

    private static PlantSpeciesEntity toEntity(PlantSpecies s) {
        PlantSpeciesEntity e = new PlantSpeciesEntity();
        e.setPerenualSpeciesId(s.perenualSpeciesId());
        e.setCommonName(s.commonName());
        e.setScientificName(s.scientificName());
        e.setWateringInterval(s.wateringInterval());
        e.setWateringIntervalUnit(WateringIntervalUnit.valueOf(s.wateringIntervalUnit().toUpperCase()));
        e.setIndoor(Boolean.TRUE.equals(s.indoor()));
        return e;
    }

    private static UserPlant toUserPlant(PlantOwnershipEntity ownership) {
        PlantSpeciesEntity e = ownership.getPlantSpecies();
        return new UserPlant(
                e.getId(),
                e.getPerenualSpeciesId(),
                e.getCommonName(),
                e.getScientificName(),
                e.getWateringInterval(),
                e.getWateringIntervalUnit().name(),
                e.isIndoor(),
                ownership.getId(),
                ownership.getOwner().getId(),
                ownership.getDrynessCounter());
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
                d.indoor());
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
    private static String wateringUnit(PerenualSpeciesDetails d) {
        var benchmark = d.wateringBenchmark();
        if (benchmark != null && benchmark.unit() != null) {
            String unit = benchmark.unit().toLowerCase();
            if (unit.startsWith("week")) return "week";
            if (unit.startsWith("month")) return "month";
            if (unit.startsWith("hour")) return "hour";
        }
        return "DAY";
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
