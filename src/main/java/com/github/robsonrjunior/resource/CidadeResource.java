package com.github.robsonrjunior.resource;

import com.github.robsonrjunior.Cidade;
import com.github.robsonrjunior.Estado;
import com.github.robsonrjunior.dto.CidadeDTO;
import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/cidades")
@Produces(MediaType.APPLICATION_JSON)
public class CidadeResource {

    @GET
    public Response listPaged(@QueryParam("page") @DefaultValue("0") int page,
                              @QueryParam("size") @DefaultValue("20") int size,
                              @QueryParam("sort") @DefaultValue("nome") String sort) {
        Sort sortBy = switch (sort) {
            case "codigoIbge" -> Sort.by("codigoIbge");
            default -> Sort.by("nome");
        };
        List<CidadeDTO> cidades = Cidade.<Cidade>findAll(sortBy)
                .page(page, size)
                .stream()
                .map(CidadeDTO::from)
                .toList();
        return Response.ok(cidades).build();
    }

    @GET
    @Path("/{codigoIbge}")
    public Response findByCodigoIbge(@PathParam("codigoIbge") Integer codigoIbge) {
        Cidade cidade = Cidade.find("codigoIbge", codigoIbge).firstResult();
        if (cidade == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(CidadeDTO.from(cidade)).build();
    }

    @GET
    @Path("/estado/{uf}")
    public Response findByEstadoUf(@PathParam("uf") String uf) {
        Estado estado = Estado.find("sigla", uf.toUpperCase()).firstResult();
        if (estado == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        List<CidadeDTO> cidades = Cidade.<Cidade>find("estado", Sort.by("nome"), estado)
                .stream()
                .map(CidadeDTO::from)
                .toList();
        return Response.ok(cidades).build();
    }

}
