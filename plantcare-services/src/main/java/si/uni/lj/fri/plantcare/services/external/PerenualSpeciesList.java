package si.uni.lj.fri.plantcare.services.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Odgovor Perenual {@code GET /api/species-list?q=...}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerenualSpeciesList(List<Item> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            int id,
            @JsonProperty("common_name") String commonName,
            @JsonProperty("scientific_name") List<String> scientificName,
            String watering) { }
}
