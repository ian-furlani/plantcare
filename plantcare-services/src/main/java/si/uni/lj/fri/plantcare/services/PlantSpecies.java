package si.uni.lj.fri.plantcare.services;

import java.util.UUID;

public record PlantSpecies(
        UUID id,
        Integer perenualSpeciesId,
        String commonName,
        String scientificName,
        Integer wateringInterval,
        String wateringIntervalUnit,
        Boolean indoor) { }