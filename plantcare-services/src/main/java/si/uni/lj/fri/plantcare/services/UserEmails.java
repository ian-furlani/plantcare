package si.uni.lj.fri.plantcare.services;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.keycloak.admin.client.Keycloak;

import java.util.UUID;

/** Looks up users' email addresses in Keycloak, which is the only place they are stored. */
@ApplicationScoped
public class UserEmails {
    @Inject
    Keycloak keycloak;

    @Inject
    @ConfigProperty(name = "plantcare.keycloak.realm", defaultValue = "plantcare-realm")
    String realm;

    /* Null if the user has no email, does not exist or Keycloak cannot be reached */
    public String find(UUID userId) {
        try {
            return keycloak.realm(realm).users().get(userId.toString()).toRepresentation().getEmail();
        } catch (WebApplicationException | ProcessingException e) {
            Log.warnf("Could not get the email of user %s: %s", userId, e.getMessage());
            return null;
        }
    }
}
