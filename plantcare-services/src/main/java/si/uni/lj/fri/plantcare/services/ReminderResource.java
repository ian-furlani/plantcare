package si.uni.lj.fri.plantcare.services;

import io.vertx.core.json.JsonObject;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import java.util.UUID;

@ApplicationScoped
public class ReminderResource {
    @Channel("reminders-requests")
    Emitter<JsonObject> quoteRequestEmitter;

    public String createReminder(ReminderMessage reminderMessage) {
        UUID uuid = UUID.randomUUID();
        reminderMessage.setMessageId(uuid);
        quoteRequestEmitter.send(new JsonObject(reminderMessage.toString()));
        return uuid.toString();
    }
}
