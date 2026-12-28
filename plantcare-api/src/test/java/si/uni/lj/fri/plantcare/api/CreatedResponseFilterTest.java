package si.uni.lj.fri.plantcare.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.model.PlantOwnership;

import java.net.URI;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreatedResponseFilterTest {
    @Mock
    ContainerRequestContext request;

    @Mock
    ContainerResponseContext response;

    @Mock
    UriInfo uri;

    @Mock
    PlantOwnership plant;

    private final CreatedResponseFilter filter = new CreatedResponseFilter();

    @Test
    public void testCreatedPlant() {
        UUID ownershipId = UUID.randomUUID();
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        when(request.getMethod()).thenReturn("POST");
        when(request.getUriInfo()).thenReturn(uri);
        when(uri.getAbsolutePathBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/v1/users/plants"));
        when(response.getEntity()).thenReturn(plant);
        when(response.getHeaders()).thenReturn(headers);
        when(plant.getOwnershipId()).thenReturn(ownershipId);

        filter.created(request, response);

        verify(response).setStatus(201);
        assertEquals(URI.create("http://localhost/v1/users/plants/" + ownershipId), headers.getFirst("Location"));
    }

    @Test
    public void testOtherRequestIsUnchanged() {
        when(request.getMethod()).thenReturn("GET");

        filter.created(request, response);

        verify(response, never()).setStatus(anyInt());
    }
}
