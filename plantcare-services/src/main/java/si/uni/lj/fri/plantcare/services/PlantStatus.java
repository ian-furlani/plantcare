package si.uni.lj.fri.plantcare.services;

import java.util.UUID;

public record PlantStatus(UUID statusId, String description, UUID plantOwnershipId, String message, String nextSteps, PlantCondition plantCondition) { }
