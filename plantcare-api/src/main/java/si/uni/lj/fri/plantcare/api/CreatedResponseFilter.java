package si.uni.lj.fri.plantcare.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;
import si.uni.lj.fri.plantcare.model.PlantOwnership;

/** Answers the creation of a plant with 201 and its Location, which the generated interface cannot express. */
public class CreatedResponseFilter {
    @ServerResponseFilter
    public void created(ContainerRequestContext request, ContainerResponseContext response) {
        if ("POST".equals(request.getMethod()) && response.getEntity() instanceof PlantOwnership plant) {
            response.setStatus(201);
            response.getHeaders().putSingle("Location", request.getUriInfo().getAbsolutePathBuilder()
                    .path(plant.getOwnershipId().toString())
                    .build());
        }
    }
}
