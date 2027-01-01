package si.uni.lj.fri.plantcare.api;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import si.uni.lj.fri.plantcare.services.ExternalApiException;
import si.uni.lj.fri.plantcare.services.UnsupportedPlantException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/** Turns every error of the API into Problem Details (RFC 9457). */
public class ProblemExceptionMappers {
    private static final Logger LOG = Logger.getLogger(ProblemExceptionMappers.class);
    private static final String MEDIA_TYPE = "application/problem+json";
    private static final String TYPE_BASE = "https://api.plantcare.si/problems/";

    private record Kind(String slug, String title, String detail) { }

    private static final Map<Integer, Kind> KINDS = Map.ofEntries(
            Map.entry(401, new Kind("unauthorized", "Unauthorized", "A valid access token is required.")),
            Map.entry(403, new Kind("forbidden", "Forbidden", "You do not have access to this resource.")),
            Map.entry(400, new Kind("invalid-request", "Invalid request", "The request cannot be processed.")),
            Map.entry(404, new Kind("not-found", "Resource not found", "The requested resource does not exist.")),
            Map.entry(405, new Kind("method-not-allowed", "Method not allowed", "This resource does not support the used method.")),
            Map.entry(415, new Kind("unsupported-media-type", "Unsupported media type", "This resource does not accept the sent content type.")),
            Map.entry(422, new Kind("unsupported-plant", "Plant not supported", "This plant is not supported.")),
            Map.entry(500, new Kind("internal-error", "Internal server error", "An unexpected error occurred.")),
            Map.entry(501, new Kind("not-implemented", "Not implemented", "This operation is not implemented yet.")),
            Map.entry(502, new Kind("external-service-error", "External service error", "The plant data service returned an error.")),
            Map.entry(503, new Kind("service-unavailable", "Service temporarily unavailable", "The request limit of the plant data service is reached. Try again later.")));

    /* Errors thrown by the resources and by JAX-RS itself (404, 405, 415, ...) */
    @ServerExceptionMapper
    public Response webApplication(WebApplicationException e, UriInfo uri) {
        Response original = e.getResponse();
        // Only messages of our own "not found" errors are meant for the client
        String detail = e.getCause() instanceof NoSuchElementException ? e.getCause().getMessage() : null;
        // Keep the headers of the original response, e.g. Allow on 405
        return problem(Response.fromResponse(original), original.getStatus(), detail, uri);
    }

    @ServerExceptionMapper
    public Response validation(ConstraintViolationException e, UriInfo uri) {
        String detail = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .collect(Collectors.joining(", "));
        return problem(Response.status(400), 400, detail, uri);
    }

    @ServerExceptionMapper
    public Response unsupportedPlant(UnsupportedPlantException e, UriInfo uri) {
        return problem(Response.status(422), 422, e.getMessage(), uri);
    }

    @ServerExceptionMapper
    public Response externalApi(ExternalApiException e, UriInfo uri) {
        LOG.warn(e.getMessage());
        // 429: their limit is used up, so we are temporarily unavailable. Anything else is a bad gateway.
        int status = e.status() == 429 ? 503 : 502;
        return problem(Response.status(status), status, null, uri);
    }

    /* Without these, the security exceptions would be caught by the mapper of unexpected errors */
    @ServerExceptionMapper({UnauthorizedException.class, AuthenticationFailedException.class})
    public Response unauthorized(RuntimeException e, UriInfo uri) {
        return problem(Response.status(401).header("WWW-Authenticate", "Bearer"), 401, null, uri);
    }

    @ServerExceptionMapper
    public Response forbidden(ForbiddenException e, UriInfo uri) {
        return problem(Response.status(403), 403, null, uri);
    }

    @ServerExceptionMapper
    public Response unexpected(Throwable e, UriInfo uri) {
        LOG.error("Unhandled error", e);
        return problem(Response.status(500), 500, null, uri);
    }

    private static Response problem(Response.ResponseBuilder response, int status, String detail, UriInfo uri) {
        Kind kind = KINDS.get(status);
        // The generated Problem class extends HashMap and serializes "empty" and null fields, so it is not used
        Map<String, Object> body = new LinkedHashMap<>();
        // "about:blank" is the RFC 9457 type for problems described by the status code alone
        body.put("type", kind == null ? "about:blank" : TYPE_BASE + kind.slug());
        body.put("title", kind == null ? Response.Status.fromStatusCode(status).getReasonPhrase() : kind.title());
        body.put("status", status);
        if (detail != null || kind != null) {
            body.put("detail", detail != null ? detail : kind.detail());
        }
        body.put("instance", uri.getRequestUri().getRawPath());
        return response.type(MEDIA_TYPE).entity(body).build();
    }
}
