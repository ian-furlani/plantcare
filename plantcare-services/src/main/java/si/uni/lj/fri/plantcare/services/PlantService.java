package si.uni.lj.fri.plantcare.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesDetails;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesList;
import si.uni.lj.fri.plantcare.services.external.PlantNetIdentifyResponse;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class PlantService {
    private static final Pattern NUMBER = Pattern.compile("\\d+");
    private static final int DEFAULT_INTERVAL_DAYS = 7;

    @Inject
    @RestClient
    PerenualClient perenual;

    @Inject
    @RestClient
    PlantNetClient plantNet;

    public PlantSpecies identifyPlant(byte[] image) {
        PlantNetIdentifyResponse response = call(() -> plantNet.identify(image));
        if (response.results() == null || response.results().isEmpty()) {
            throw new NoSuchElementException("Plant could not be identified");
        }
        String scientificName = response.results().get(0).species().scientificNameWithoutAuthor();
        return findPlant(scientificName);
    }

    public PlantSpecies findPlant(String name) {
        PerenualSpeciesList list = call(() -> perenual.search(name));
        if (list.data() == null || list.data().isEmpty()) {
            throw new NoSuchElementException("No species found for: " + name);
        }
        PerenualSpeciesDetails details = call(() -> perenual.details(list.data().get(0).id()));
        return toPlantSpecies(details);
    }

    public void addPlantToCollection(UUID userId, PlantSpecies plantSpecies) {
        throw new UnsupportedOperationException("Persistence is not implemented yet");
    }

    public void addPlantToCollection(UUID userId, byte[] image) {
        addPlantToCollection(userId, identifyPlant(image));
    }

    public ArrayList<PlantSpecies> listPlants(UUID userId) {
        return new ArrayList<>();
    }

    public PlantStatus getPlantStatus(UUID plantOwnershipId) {
        throw new UnsupportedOperationException("Persistence is not implemented yet");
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

    private static String wateringUnit(PerenualSpeciesDetails d) {
        var benchmark = d.wateringBenchmark();
        if (benchmark != null && benchmark.unit() != null) {
            String unit = benchmark.unit().toLowerCase();
            if (unit.startsWith("week")) return "WEEK";
            if (unit.startsWith("month")) return "MONTH";
            if (unit.startsWith("hour")) return "HOUR";
        }
        return "DAY";
    }

    private static <T> T call(java.util.function.Supplier<T> request) {
        try {
            return request.get();
        } catch (WebApplicationException e) {
            throw new IllegalStateException("External API error: HTTP " + e.getResponse().getStatus(), e);
        }
    }
}
