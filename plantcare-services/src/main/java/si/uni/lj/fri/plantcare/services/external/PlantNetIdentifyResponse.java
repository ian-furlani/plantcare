package si.uni.lj.fri.plantcare.services.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/* PlantNet API response */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlantNetIdentifyResponse(String bestMatch, List<Result> results) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(double score, Species species) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Species(
            String scientificNameWithoutAuthor,
            String scientificName,
            List<String> commonNames) { }
}
