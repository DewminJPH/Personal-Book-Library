package com.example.library.ui;

import com.example.library.LibraryApplication;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = LibraryApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookSeleniumTest {

    @LocalServerPort
    int port;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    private String baseUrl() {
        return "http://localhost:" + port + "/books";
    }

    private void addBook(String title, String author, String isbn) {
        driver.get(baseUrl());

        WebElement titleInput = driver.findElement(By.cssSelector("#addBookForm #title"));
        titleInput.clear();
        titleInput.sendKeys(title);

        WebElement authorInput = driver.findElement(By.cssSelector("#addBookForm #author"));
        authorInput.clear();
        authorInput.sendKeys(author);

        WebElement isbnInput = driver.findElement(By.cssSelector("#addBookForm #isbn"));
        isbnInput.clear();
        isbnInput.sendKeys(isbn);

        driver.findElement(By.id("addBookBtn")).click();

        // Wait until the new row with the title appears in the table
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//table[@id='booksTable']//td[normalize-space()='" + title + "']")));
    }

    @Test
    void addBook_viaUI_listShowsIt() throws IOException {
        String title = "Domain-Driven Design";
        String author = "Eric Evans";
        String isbn = "9780321125217";

        addBook(title, author, isbn);

        // Verify page contains the new book
        String page = driver.getPageSource();
        if (!page.contains(title)) {
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target/selenium-page.html"), page, StandardCharsets.UTF_8);
        }
        assertTrue(page.contains(title), "Expected newly added book to appear in the table");
    }

    @Test
    void searchBooks_viaUI_filtersList() {
        // Seed two books
        addBook("Clean Code", "Robert C. Martin", "9780132350884");
        addBook("Effective Java", "Joshua Bloch", "9780134685991");

        // Use the search form to filter for "Clean"
        driver.get(baseUrl());
        WebElement searchInput = driver.findElement(By.cssSelector("#searchForm input[name='search']"));
        searchInput.clear();
        searchInput.sendKeys("Clean");
        driver.findElement(By.cssSelector("#searchForm button[type='submit']")).click();

        // Wait for the filtered result
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//table[@id='booksTable']//td[normalize-space()='Clean Code']")));

        String filtered = driver.getPageSource();
        assertTrue(filtered.contains("Clean Code"), "Expected 'Clean Code' in filtered results");
        assertFalse(filtered.contains("Effective Java"), "Did not expect 'Effective Java' in filtered results");
    }
}