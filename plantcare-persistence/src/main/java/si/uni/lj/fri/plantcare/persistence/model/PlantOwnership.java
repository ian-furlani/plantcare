package si.uni.lj.fri.plantcare.persistence.model;

import java.math.BigDecimal;
import java.util.UUID;

/** The owner is a Keycloak user: ownerId is the token's subject. */
public record PlantOwnership(
        UUID id,
        PlantSpecies plantSpecies,
        UUID ownerId,
        Integer drynessCounter,
        BigDecimal latitude,
        BigDecimal longitude
) { }
