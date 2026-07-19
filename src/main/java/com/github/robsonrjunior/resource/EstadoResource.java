package com.github.robsonrjunior.resource;

import com.github.robsonrjunior.Estado;
import com.github.robsonrjunior.dto.EstadoDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/estados")
@Produces(MediaType.APPLICATION_JSON)
public class EstadoResource {

    @GET
    public Response listOrFind(@QueryParam("codigoIbge") Integer codigoIbge,
                               @QueryParam("uf") String uf) {
        if (codigoIbge != null) {
            return findByCodigoIbge(codigoIbge);
        }
        if (uf != null) {
            return findByUf(uf);
        }
        return listAll();
    }

    private Response listAll() {
        List<EstadoDTO> estados = Estado.<Estado>listAll()
                .stream()
                .map(EstadoDTO::from)
                .toList();
        return Response.ok(estados).build();
    }

    private Response findByCodigoIbge(Integer codigoIbge) {
        Estado estado = Estado.find("codigoIbge", codigoIbge).firstResult();
        if (estado == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(EstadoDTO.from(estado)).build();
    }

    private Response findByUf(String uf) {
        Estado estado = Estado.find("sigla", uf.toUpperCase()).firstResult();
        if (estado == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(EstadoDTO.from(estado)).build();
    }

}
