package si.uni.lj.fri.plantcare.services.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Odgovor Perenual {@code GET /api/species/details/{id}}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerenualSpeciesDetails(
        int id,
        @JsonProperty("common_name") String commonName,
        @JsonProperty("scientific_name") List<String> scientificName,
        Boolean indoor,
        String watering,
        @JsonProperty("watering_general_benchmark") WateringBenchmark wateringBenchmark) {

    /** {@code value} je niz, npr. {@code "5-7"} (lahko z narekovaji), {@code unit} npr. {@code "days"}. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WateringBenchmark(String value, String unit) { }
}
