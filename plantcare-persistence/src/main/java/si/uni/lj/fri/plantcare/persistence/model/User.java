package si.uni.lj.fri.plantcare.persistence.model;

import java.util.UUID;

public record User(UUID id, String username, String email) { }
