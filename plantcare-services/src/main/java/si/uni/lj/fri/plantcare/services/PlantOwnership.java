package si.uni.lj.fri.plantcare.services;

import java.util.UUID;

public record PlantOwnership(
        UUID id,
        UUID plantSpeciesId,
        UUID plantOwnerId,
        Integer drynessCounter)
{ }
