
package com.ipsas.webtours.tests;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WebToursHomeTest {

    private WebDriver driver;

    private static final String BASE_URL =
            "http://127.0.0.1:1080/WebTours/index.htm";

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--start-maximized");

        // Selenium Manager gère automatiquement ChromeDriver.
        driver = new ChromeDriver(options);
    }

    @Test
    void shouldLoadWebToursHomePage() {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(15));

        // 1. Ouvrir WebTours
        driver.get(BASE_URL);

        // 2. Vérifier le titre
        wait.until(ExpectedConditions.titleIs("Web Tours"));

        assertEquals(
                "Web Tours",
                driver.getTitle(),
                "Le titre de la page est incorrect."
        );

        // 3. Vérifier la présence de la frame header
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.name("header")
        ));

        // 4. Vérifier la présence de la frame body
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.name("body")
        ));

        // 5. Vérifier que la frame header est accessible
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                By.name("header")
        ));

        driver.switchTo().defaultContent();

        // 6. Vérifier que la frame body est accessible
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                By.name("body")
        ));

        driver.switchTo().defaultContent();

        System.out.println(
                "FT-001 : Page WebTours chargée avec succès."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
