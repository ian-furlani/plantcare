package si.uni.lj.fri.plantcare.services;

import java.util.UUID;

public record PlantStatus(UUID statusId, String description, UUID plantOwnershipId, UUID plantSpeciesId, String message, String nextSteps, PlantCondition plantCondition) { }
