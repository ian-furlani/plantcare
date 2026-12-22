package si.uni.lj.fri.plantcare.persistence.model;

import java.util.UUID;

public record PlantOwnership(
        UUID id,
        PlantSpecies plantSpecies,
        UUID ownerId,
        Integer drynessCounter) { }
