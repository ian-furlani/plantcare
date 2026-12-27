package si.uni.lj.fri.plantcare.api;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.uni.lj.fri.plantcare.services.ExternalApiException;
import si.uni.lj.fri.plantcare.services.UnsupportedPlantException;

import java.net.URI;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProblemExceptionMappersTest {
    @Mock
    UriInfo uri;

    private final ProblemExceptionMappers mappers = new ProblemExceptionMappers();

    @Test
    public void testNotFoundKeepsOurMessage() {
        mockUri();
        var cause = new NoSuchElementException("Plant could not be deleted.");

        Response response = mappers.webApplication(new NotFoundException(cause.getMessage(), cause), uri);

        assertProblem(response, 404, "Plant could not be deleted.");
    }

    @Test
    public void testNotFoundHidesOtherMessages() {
        mockUri();

        Response response = mappers.webApplication(new NotFoundException("internal detail"), uri);

        assertProblem(response, 404, "The requested resource does not exist.");
    }

    @Test
    public void testUnsupportedPlant() {
        mockUri();
        var exception = new UnsupportedPlantException("Rare");

        assertProblem(mappers.unsupportedPlant(exception, uri), 422, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"429, 503", "500, 502", "404, 502"})
    public void testExternalApi(int externalStatus, int expected) {
        mockUri();
        var exception = new ExternalApiException(externalStatus, new RuntimeException());

        assertEquals(expected, mappers.externalApi(exception, uri).getStatus());
    }

    @Test
    public void testUnexpectedError() {
        mockUri();

        assertProblem(mappers.unexpected(new IllegalStateException("secret"), uri),
                500, "An unexpected error occurred.");
    }

    private void mockUri() {
        when(uri.getRequestUri()).thenReturn(URI.create("http://localhost/v1/users/plants"));
    }

    private static void assertProblem(Response response, int status, String detail) {
        assertEquals(status, response.getStatus());
        assertEquals("application/problem+json", response.getMediaType().toString());
        Map<?, ?> body = (Map<?, ?>) response.getEntity();
        assertEquals(detail, body.get("detail"));
        assertEquals("/v1/users/plants", body.get("instance"));
    }
}
