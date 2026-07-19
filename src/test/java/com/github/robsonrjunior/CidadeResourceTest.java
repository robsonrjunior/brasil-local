package com.github.robsonrjunior;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CidadeResourceTest {

    @AfterEach
    void cleanup() {
        QuarkusTransaction.requiringNew().run(() -> {
            Cidade.deleteAll();
            Estado.deleteAll();
        });
    }

    @Test
    void testListEmpty() {
        given()
                .when().get("/api/cidades")
                .then()
                .statusCode(200)
                .body(equalTo("[]"));
    }

    @Test
    void testFindByCodigoIbgeNotFound() {
        given()
                .when().get("/api/cidades/9999999")
                .then()
                .statusCode(404);
    }

    @Test
    void testFindByEstadoUfNotFound() {
        given()
                .when().get("/api/cidades/estado/XX")
                .then()
                .statusCode(404);
    }

    @Test
    void testEstadoWithoutCitiesReturnsEmptyList() {
        QuarkusTransaction.requiringNew().run(() -> {
            Estado rj = new Estado();
            rj.codigoIbge = 33;
            rj.nome = "Rio de Janeiro";
            rj.sigla = "RJ";
            rj.persist();
        });

        given()
                .when().get("/api/cidades/estado/RJ")
                .then()
                .statusCode(200)
                .body(equalTo("[]"));
    }

    @Test
    void testListPagedDefault() {
        seedData();

        given()
                .when().get("/api/cidades")
                .then()
                .statusCode(200)
                .body("size()", is(3));
    }

    @Test
    void testListSortedByNome() {
        seedData();

        given()
                .when().get("/api/cidades?sort=nome")
                .then()
                .statusCode(200)
                .body("[0].nome", equalTo("Belo Horizonte"))
                .body("[1].nome", equalTo("Campinas"))
                .body("[2].nome", equalTo("São Paulo"));
    }

    @Test
    void testListSortedByCodigoIbge() {
        seedData();

        given()
                .when().get("/api/cidades?sort=codigoIbge")
                .then()
                .statusCode(200)
                .body("[0].codigoIbge", is(3106200))
                .body("[1].codigoIbge", is(3509502))
                .body("[2].codigoIbge", is(3550308));
    }

    @Test
    void testListPaginated() {
        seedData();

        given()
                .when().get("/api/cidades?page=0&size=2")
                .then()
                .statusCode(200)
                .body("size()", is(2));
    }

    @Test
    void testFindByCodigoIbgeFound() {
        seedData();

        given()
                .when().get("/api/cidades/3550308")
                .then()
                .statusCode(200)
                .body("codigoIbge", is(3550308))
                .body("nome", equalTo("São Paulo"))
                .body("estado.codigoIbge", is(35))
                .body("estado.nome", equalTo("São Paulo"))
                .body("estado.sigla", equalTo("SP"));
    }

    @Test
    void testFindByEstadoUf() {
        seedData();

        given()
                .when().get("/api/cidades/estado/SP")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("[0].estado.sigla", equalTo("SP"))
                .body("[1].estado.sigla", equalTo("SP"));
    }

    private void seedData() {
        QuarkusTransaction.requiringNew().run(() -> {
            Estado sp = new Estado();
            sp.codigoIbge = 35;
            sp.nome = "São Paulo";
            sp.sigla = "SP";
            sp.persist();

            Estado mg = new Estado();
            mg.codigoIbge = 31;
            mg.nome = "Minas Gerais";
            mg.sigla = "MG";
            mg.persist();

            Cidade spCidade = new Cidade();
            spCidade.codigoIbge = 3550308;
            spCidade.nome = "São Paulo";
            spCidade.estado = sp;
            spCidade.persist();

            Cidade campinas = new Cidade();
            campinas.codigoIbge = 3509502;
            campinas.nome = "Campinas";
            campinas.estado = sp;
            campinas.persist();

            Cidade bh = new Cidade();
            bh.codigoIbge = 3106200;
            bh.nome = "Belo Horizonte";
            bh.estado = mg;
            bh.persist();
        });
    }
}
