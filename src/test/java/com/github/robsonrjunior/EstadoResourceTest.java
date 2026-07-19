package com.github.robsonrjunior;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class EstadoResourceTest {

    @AfterEach
    void cleanup() {
        QuarkusTransaction.requiringNew().run(() -> {
            Estado.deleteAll();
        });
    }

    @Test
    void testListEmpty() {
        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body(equalTo("[]"));
    }

    @Test
    void testFindByCodigoIbgeNotFound() {
        given()
                .when().get("/api/estados?codigoIbge=999")
                .then()
                .statusCode(404);
    }

    @Test
    void testFindByUfNotFound() {
        given()
                .when().get("/api/estados?uf=XX")
                .then()
                .statusCode(404);
    }

    @Test
    void testListWithData() {
        seedEstados();

        given()
                .when().get("/api/estados")
                .then()
                .statusCode(200)
                .body("size()", is(2));
    }

    @Test
    void testFindByCodigoIbgeFound() {
        seedEstados();

        given()
                .when().get("/api/estados?codigoIbge=35")
                .then()
                .statusCode(200)
                .body("codigoIbge", is(35))
                .body("nome", equalTo("São Paulo"))
                .body("sigla", equalTo("SP"));
    }

    @Test
    void testFindByUfFound() {
        seedEstados();

        given()
                .when().get("/api/estados?uf=mg")
                .then()
                .statusCode(200)
                .body("codigoIbge", is(31))
                .body("nome", equalTo("Minas Gerais"))
                .body("sigla", equalTo("MG"));
    }

    private void seedEstados() {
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
        });
    }
}
