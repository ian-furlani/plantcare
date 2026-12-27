package si.uni.lj.fri.plantcare.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.OffsetDateTime;
import java.util.UUID;

@RegisterForReflection
public class ReminderMessage {
    public UUID messageId;
    public UUID userId;
    public UUID plantOwnershipId;
    public String header;
    public String body;
    public OffsetDateTime validUntil;
    public String userEmail;

    public ReminderMessage() {}

    public ReminderMessage(UUID userId, UUID plantOwnershipId,  String header, String body, OffsetDateTime validUntil, String userEmail) {
        this.userId = userId;
        this.plantOwnershipId = plantOwnershipId;
        this.header = header;
        this.body = body;
        this.validUntil = validUntil;
        this.userEmail = userEmail;
    }

    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }

    // JSON of message
    @Override
    public String toString() {
        // ISO-8601 with offset, e.g. 2026-12-28T17:12:35+01:00
        ObjectMapper mapper = new ObjectMapper()
                .findAndRegisterModules()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}