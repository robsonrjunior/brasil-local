package com.github.robsonrjunior;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.github.robsonrjunior.provider.LocalidadesProvider;
import com.github.robsonrjunior.provider.MunicipioExterno;
import com.github.robsonrjunior.provider.ProviderException;
import com.github.robsonrjunior.provider.UfExterna;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ImportacaoResourceTest {

    @InjectMock
    LocalidadesProvider provider;

    @AfterEach
    void cleanup() {
        QuarkusTransaction.requiringNew().run(() -> {
            Cidade.deleteAll();
            Estado.deleteAll();
        });
    }

    @Test
    void testImportacaoCompleta() {
        when(provider.buscarUfs()).thenReturn(List.of(
                uf(35, "SP", "São Paulo"),
                uf(42, "SC", "Santa Catarina")));
        when(provider.buscarMunicipios("SP")).thenReturn(List.of(
                municipio(3550308, "São Paulo"),
                municipio(3509502, "Campinas")));
        when(provider.buscarMunicipios("SC")).thenReturn(List.of(
                municipio(4205407, "Florianópolis")));

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("[0].uf", equalTo("SC"))
                .body("[0].estadoImportado", is(true))
                .body("[0].cidadesImportadas", is(true))
                .body("[0].totalCidades", is(1))
                .body("[0].erro", nullValue())
                .body("[1].uf", equalTo("SP"))
                .body("[1].estadoImportado", is(true))
                .body("[1].cidadesImportadas", is(true))
                .body("[1].totalCidades", is(2))
                .body("[1].erro", nullValue());

        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body("size()", is(2));

        given()
                .when().get("/api/estados?uf=SP")
                .then()
                .statusCode(200)
                .body("codigoIbge", is(35))
                .body("nome", equalTo("São Paulo"));

        given()
                .when().get("/api/cidades/3550308")
                .then()
                .statusCode(200)
                .body("nome", equalTo("São Paulo"))
                .body("estado.sigla", equalTo("SP"));

        given()
                .when().get("/api/cidades/estado/sp")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("[0].nome", equalTo("Campinas"));
    }

    @Test
    void testFalhaTotalUfsPreservaDadosAnteriores() {
        seedDadosAnteriores();
        when(provider.buscarUfs()).thenThrow(
                new ProviderException("buscar UFs", null, new RuntimeException("timeout simulado")));

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(502)
                .body("erro", containsString("UFs"));

        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].sigla", equalTo("MG"));

        given()
                .when().get("/api/cidades/estado/MG")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].nome", equalTo("Belo Horizonte"));
    }

    @Test
    void testFalhaParcialMunicipiosDeUmaUf() {
        when(provider.buscarUfs()).thenReturn(List.of(
                uf(35, "SP", "São Paulo"),
                uf(42, "SC", "Santa Catarina")));
        when(provider.buscarMunicipios("SP")).thenThrow(
                new ProviderException("buscar municípios", "SP", new RuntimeException("erro simulado")));
        when(provider.buscarMunicipios("SC")).thenReturn(List.of(
                municipio(4205407, "Florianópolis")));

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("[0].uf", equalTo("SC"))
                .body("[0].cidadesImportadas", is(true))
                .body("[0].totalCidades", is(1))
                .body("[1].uf", equalTo("SP"))
                .body("[1].estadoImportado", is(true))
                .body("[1].cidadesImportadas", is(false))
                .body("[1].totalCidades", is(0))
                .body("[1].erro", notNullValue());

        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body("size()", is(2));

        given()
                .when().get("/api/cidades/estado/SP")
                .then()
                .statusCode(200)
                .body("size()", is(0));

        given()
                .when().get("/api/cidades/estado/SC")
                .then()
                .statusCode(200)
                .body("size()", is(1));
    }

    @Test
    void testImportacoesConsecutivas() {
        when(provider.buscarUfs()).thenReturn(List.of(uf(35, "SP", "São Paulo")));
        when(provider.buscarMunicipios("SP")).thenReturn(List.of(municipio(3550308, "São Paulo")));

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(200);

        when(provider.buscarUfs()).thenReturn(List.of(uf(42, "SC", "Santa Catarina")));
        when(provider.buscarMunicipios("SC")).thenReturn(List.of(
                municipio(4205407, "Florianópolis"),
                municipio(4216602, "São José")));

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].uf", equalTo("SC"))
                .body("[0].cidadesImportadas", is(true))
                .body("[0].totalCidades", is(2));

        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].sigla", equalTo("SC"));

        given()
                .when().get("/api/cidades/estado/SC")
                .then()
                .statusCode(200)
                .body("size()", is(2));
    }

    @Test
    void testImportacaoConcorrenteRecebe409() throws Exception {
        CountDownLatch entrou = new CountDownLatch(1);
        CountDownLatch libera = new CountDownLatch(1);
        when(provider.buscarUfs()).thenAnswer(invocation -> {
            entrou.countDown();
            libera.await(10, TimeUnit.SECONDS);
            return List.of(uf(35, "SP", "São Paulo"));
        });
        when(provider.buscarMunicipios("SP")).thenReturn(List.of(municipio(3550308, "São Paulo")));

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<Integer> primeira = executor.submit(
                    () -> given().when().post("/api/importacao").getStatusCode());

            assertTrue(entrou.await(10, TimeUnit.SECONDS), "primeira importação não iniciou");

            given()
                    .when().post("/api/importacao")
                    .then()
                    .statusCode(409)
                    .body("erro", notNullValue());

            libera.countDown();
            assertEquals(200, primeira.get(30, TimeUnit.SECONDS));
        } finally {
            libera.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void testLimiteDeCincoRequisicoesSimultaneas() {
        List<UfExterna> ufs = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            ufs.add(uf(100 + i, (char) ('A' + i) + "X", "Estado " + i));
        }
        when(provider.buscarUfs()).thenReturn(ufs);

        AtomicInteger emAndamento = new AtomicInteger();
        AtomicInteger maximoSimultaneo = new AtomicInteger();
        AtomicInteger sequencia = new AtomicInteger();
        when(provider.buscarMunicipios(anyString())).thenAnswer(invocation -> {
            int atual = emAndamento.incrementAndGet();
            maximoSimultaneo.accumulateAndGet(atual, Math::max);
            try {
                Thread.sleep(100);
            } finally {
                emAndamento.decrementAndGet();
            }
            return List.of(municipio(10000 + sequencia.incrementAndGet(), "Cidade " + invocation.getArgument(0)));
        });

        given()
                .when().post("/api/importacao")
                .then()
                .statusCode(200)
                .body("size()", is(12))
                .body("findAll { !it.cidadesImportadas }.size()", is(0));

        assertTrue(maximoSimultaneo.get() <= 5,
                "máximo de requisições simultâneas foi " + maximoSimultaneo.get());
    }

    private void seedDadosAnteriores() {
        QuarkusTransaction.requiringNew().run(() -> {
            Estado mg = new Estado();
            mg.codigoIbge = 31;
            mg.nome = "Minas Gerais";
            mg.sigla = "MG";
            mg.persist();

            Cidade bh = new Cidade();
            bh.codigoIbge = 3106200;
            bh.nome = "Belo Horizonte";
            bh.estado = mg;
            bh.persist();
        });
    }

    private static UfExterna uf(int codigoIbge, String sigla, String nome) {
        return new UfExterna(codigoIbge, sigla, nome);
    }

    private static MunicipioExterno municipio(int codigoIbge, String nome) {
        return new MunicipioExterno(codigoIbge, nome);
    }

}
