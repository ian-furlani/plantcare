package si.uni.lj.fri.plantcare.services;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import java.util.UUID;

@ApplicationScoped
public class ReminderResource {
    @Channel("reminders-requests")
    Emitter<String> quoteRequestEmitter;

    public String createReminder(ReminderMessage reminderMessage) {
        UUID uuid = UUID.randomUUID();
        reminderMessage.setMessageId(uuid);
        quoteRequestEmitter.send(reminderMessage.toString());
        return uuid.toString();
    }
}
