package com.github.robsonrjunior.resource;

import com.github.robsonrjunior.dto.ErroDTO;
import com.github.robsonrjunior.dto.ImportacaoUfDTO;
import com.github.robsonrjunior.service.ColetaUfsException;
import com.github.robsonrjunior.service.ImportacaoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Path("/api/importacao")
@Produces(MediaType.APPLICATION_JSON)
public class ImportacaoResource {

    private static final ReentrantLock TRAVA = new ReentrantLock();

    @Inject
    ImportacaoService importacaoService;

    @POST
    public Response importar() {
        if (!TRAVA.tryLock()) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErroDTO("Importação já em andamento"))
                    .build();
        }
        try {
            List<ImportacaoUfDTO> relatorio = importacaoService.importar();
            return Response.ok(relatorio).build();
        } catch (ColetaUfsException e) {
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(new ErroDTO(e.getMessage()))
                    .build();
        } finally {
            TRAVA.unlock();
        }
    }

}
