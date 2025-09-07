// src/test/java/com/example/library/bdd/steps/LibrarySteps.java
package com.example.library.bdd.steps;

import com.example.library.LibraryApplication;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import io.cucumber.spring.CucumberContextConfiguration;

import java.util.Map;

@CucumberContextConfiguration
@SpringBootTest(classes = LibraryApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LibrarySteps {

    @LocalServerPort
    int port;

    @Given("the library API is running")
    public void apiRunning() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @When("I add a book titled {string} by {string} with isbn {string}")
    public void addBook(String title, String author, String isbn) {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("title", title, "author", author, "isbn", isbn))
                .when().post("/api/books")
                .then().statusCode(201);
    }

    @Then("I can find {string} in the results")
    public void assertInResults(String title) {
        RestAssured.given()
                .when().get("/api/books?search=" + title)
                .then().statusCode(200)
                .body("title", Matchers.hasItem(title));
    }
}