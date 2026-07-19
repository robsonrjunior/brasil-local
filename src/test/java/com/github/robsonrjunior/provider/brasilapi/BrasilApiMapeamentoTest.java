package com.github.robsonrjunior.provider.brasilapi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.robsonrjunior.provider.MunicipioExterno;
import com.github.robsonrjunior.provider.UfExterna;
import java.util.List;
import org.junit.jupiter.api.Test;

class BrasilApiMapeamentoTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void deveDesserializarEMapearUf() throws Exception {
        String json = """
                [
                  {
                    "id": 35,
                    "sigla": "SP",
                    "nome": "São Paulo",
                    "regiao": {
                      "id": 3,
                      "sigla": "SE",
                      "nome": "Sudeste"
                    },
                    "populacao_estimada": 45969144,
                    "periodo": "2024"
                  }
                ]
                """;

        List<BrasilApiUf> ufs = mapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(1, ufs.size());
        UfExterna uf = ufs.getFirst().toExterna();
        assertEquals(35, uf.codigoIbge());
        assertEquals("SP", uf.sigla());
        assertEquals("São Paulo", uf.nome());
    }

    @Test
    void deveDesserializarEMapearMunicipio() throws Exception {
        String json = """
                [
                  {
                    "nome": "Tubarão",
                    "codigo_ibge": "421870705"
                  },
                  {
                    "nome": "Urussanga",
                    "codigo_ibge": "421900205"
                  }
                ]
                """;

        List<BrasilApiMunicipio> municipios = mapper.readValue(json, new TypeReference<>() {
        });

        assertEquals(2, municipios.size());
        MunicipioExterno municipio = municipios.getFirst().toExterno();
        assertEquals(421870705, municipio.codigoIbge());
        assertEquals("Tubarão", municipio.nome());
    }

}
