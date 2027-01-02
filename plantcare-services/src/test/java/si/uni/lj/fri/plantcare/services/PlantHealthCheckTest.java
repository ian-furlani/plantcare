package si.uni.lj.fri.plantcare.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.persistence.dao.PlantOwnershipDao;
import si.uni.lj.fri.plantcare.persistence.model.PlantOwnership;
import si.uni.lj.fri.plantcare.persistence.model.PlantSpecies;
import si.uni.lj.fri.plantcare.persistence.model.WateringIntervalUnit;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlantHealthCheckTest {
    @Mock
    PlantOwnershipDao ownerships;

    @Mock
    PlantService plantService;

    @Mock
    UserEmails userEmails;

    @Mock
    ReminderResource reminders;

    @InjectMocks
    PlantHealthCheck healthCheck;

    @Test
    public void testReminderIsSentToTheEmailStoredInKeycloak() {
        UUID ownerId = UUID.randomUUID();
        PlantSpecies species = new PlantSpecies(UUID.randomUUID(), 1000, "Lavender",
                "Lavandula angustifolia", 7, WateringIntervalUnit.DAY, false);
        PlantOwnership ownership = new PlantOwnership(UUID.randomUUID(), species, ownerId, 0,
                new BigDecimal("46.050000"), new BigDecimal("14.468000"));
        when(ownerships.getAll()).thenReturn(List.of(ownership));
        when(plantService.statusOf(ownership)).thenReturn(new PlantStatus(UUID.randomUUID(), "Dry for 0 days",
                ownership.id(), species.id(), "Plant is well watered", "No action needed", PlantCondition.EXCELLENT));
        when(userEmails.find(ownerId)).thenReturn("owner@example.com");

        healthCheck.check_all();

        ArgumentCaptor<ReminderMessage> sent = ArgumentCaptor.forClass(ReminderMessage.class);
        verify(reminders).createReminder(sent.capture());
        assertEquals("owner@example.com", sent.getValue().userEmail);
    }
}
