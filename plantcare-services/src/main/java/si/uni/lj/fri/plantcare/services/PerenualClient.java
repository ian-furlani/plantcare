package si.uni.lj.fri.plantcare.services;

import io.quarkus.rest.client.reactive.ClientQueryParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesDetails;
import si.uni.lj.fri.plantcare.services.external.PerenualSpeciesList;

@RegisterRestClient(configKey = "perenual")
@ClientQueryParam(name = "key", value="${perenual-api.key}")
@Path("/api")
public interface PerenualClient {
    @GET
    @Path("/species-list")
    PerenualSpeciesList search(@QueryParam("q") String query);

    @GET @Path("/species/details/{id}")
    PerenualSpeciesDetails details(@PathParam("id") int id);
}
