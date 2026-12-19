package si.uni.lj.fri.plantcare.services;

import io.quarkus.rest.client.reactive.ClientQueryParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import si.uni.lj.fri.plantcare.services.external.PlantNetDiseaseResponse;
import si.uni.lj.fri.plantcare.services.external.PlantNetIdentifyResponse;

@RegisterRestClient(configKey = "plantnet")
@ClientQueryParam(name = "api-key", value = "${plantnet-api.key}")
@Path("/v2")
public interface PlantNetClient {
    @POST
    @Path("/identify/all")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    PlantNetIdentifyResponse identify(@RestForm("images") @PartType(MediaType.APPLICATION_OCTET_STREAM) byte[] image);

    @POST
    @Path("/diseases/identify")
    // Disease descriptions come in the requested language
    @ClientQueryParam(name = "lang", value = "en")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    PlantNetDiseaseResponse identifyDisease(@RestForm("images") @PartType(MediaType.APPLICATION_OCTET_STREAM) byte[] image);
}
