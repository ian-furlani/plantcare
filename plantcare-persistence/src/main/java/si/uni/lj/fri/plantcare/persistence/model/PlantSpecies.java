package si.uni.lj.fri.plantcare.persistence.model;

import java.math.BigDecimal;
import java.util.UUID;

public record PlantSpecies(
        UUID id,
        Integer perenualSpeciesId,
        String commonName,
        String scientificName,
        Integer wateringInterval,
        WateringIntervalUnit wateringIntervalUnit,
        boolean indoor) { }