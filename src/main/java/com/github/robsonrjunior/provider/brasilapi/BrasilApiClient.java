package com.github.robsonrjunior.provider.brasilapi;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "brasilapi")
@Path("/api/ibge")
@Produces(MediaType.APPLICATION_JSON)
public interface BrasilApiClient {

    @GET
    @Path("/uf/v1")
    List<BrasilApiUf> buscarUfs();

    @GET
    @Path("/municipios/v1/{siglaUF}")
    List<BrasilApiMunicipio> buscarMunicipios(@PathParam("siglaUF") String siglaUf);

}
