package si.uni.lj.fri.plantcare.services.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/* Response of PlantNet POST /v2/diseases/identify. Results are ordered by score, descending. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlantNetDiseaseResponse(List<Result> results) {

    /* name is the EPPO code of the disease, score is between 0 and 1. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(String name, double score, String description) { }
}
