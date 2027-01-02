package si.uni.lj.fri.plantcare.services;

import java.math.BigDecimal;
import java.util.UUID;

public record UserPlant(
        UUID id,
        Integer perenualSpeciesId,
        String commonName,
        String scientificName,
        Integer wateringInterval,
        String wateringIntervalUnit,
        Boolean indoor,
        UUID ownershipId,
        UUID ownerId,
        Integer drynessCounter,
        BigDecimal latitude,
        BigDecimal longitude) { }
