package si.uni.lj.fri.plantcare.services;

import io.quarkus.logging.Log;
import io.quarkus.runtime.LaunchMode;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.uni.lj.fri.plantcare.persistence.dao.PlantOwnershipDao;
import si.uni.lj.fri.plantcare.persistence.dao.PlantSpeciesDao;
import si.uni.lj.fri.plantcare.persistence.dao.UserDao;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.User;

import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class PlantHealthCheck {
    @Inject
    PlantOwnershipDao plantOwnershipDao;

    @Inject
    PlantSpeciesDao plantSpeciesDao;

    @Inject
    UserDao userDao;

    @Inject
    ReminderResource reminderResource;

    @Inject
    PlantService plantService;

    private static final int NOTIFICATION_DRYNESS_THRESHOLD = LaunchMode.current() == LaunchMode.DEVELOPMENT ? 7: 3;

    /* Checks all owned plants (plantOwnership entities) for those that have a sign of drought */
    @Scheduled(every="${plantcare.check.every:P1D}")
    public void check_all() {
        List<PlantOwnership> allOwnerships = plantOwnershipDao.getAll();

        Log.infof("Checking %d ownerships with dryness threshold %d", allOwnerships.size(), NOTIFICATION_DRYNESS_THRESHOLD);

        for (PlantOwnership plantOwnership : allOwnerships) {
            if (plantOwnership.drynessCounter() <= NOTIFICATION_DRYNESS_THRESHOLD) {
                User owner = userDao.getById(plantOwnership.ownerId()).orElseThrow(() -> new IllegalStateException("User with id " + plantOwnership.id() + " does not exist"));
                PlantSpecies plantSpecies = plantOwnership.plantSpecies();
                PlantStatus plantStatus = plantService.getPlantStatus(plantOwnership.id());

                String messageHeader = "Your " + plantSpecies.commonName() + " (" + plantSpecies.scientificName() + ")" + "needs attention!";
                String messageBody = "The condition of your plant has been evaluated as " + plantStatus.plantCondition().toString() + ".\n" + "\nMessage: " + plantStatus.message() + "\nDescription: " + plantStatus.description() + "\nNext steps: " + plantStatus.nextSteps();

                // Valid until the next day (next message firing)
                ReminderMessage reminderMessage = new ReminderMessage(plantOwnership.ownerId(), plantOwnership.id(), messageHeader, messageBody, OffsetDateTime.now().plusDays(1), owner.email());
                reminderResource.createReminder(reminderMessage);
                Log.infof("Sent message: %s", reminderMessage.toString());
            }
        }
    }
}
