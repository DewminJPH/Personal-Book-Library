// src/test/java/com/example/library/api/BookApiTest.java
package com.example.library.api;

import com.example.library.LibraryApplication;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;

import static io.restassured.RestAssured.given;

@SpringBootTest(classes = LibraryApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookApiTest {

    @LocalServerPort
    int port;

    @BeforeEach
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @Test
    void createBook_thenListContainsIt() {
        given().contentType(ContentType.JSON)
                .body(Map.of("title","Clean Architecture","author","Robert C. Martin","isbn","9780134494166"))
                .when().post("/api/books")
                .then().statusCode(201);

        given().when().get("/api/books?search=Architecture")
                .then().statusCode(200)
                .body("title", Matchers.hasItem("Clean Architecture"));
    }

    @Test
    void createBook_invalidIsbn_returns400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("title","Bad ISBN Book","author","Anon","isbn","12"))
                .when().post("/api/books")
                .then().statusCode(400);
    }
}