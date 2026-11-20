
package com.ipsas.webtours.tests;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

@Tag("PT")
public class WebToursUnauthorizedAccessTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String HOME_URL =
            "http://127.0.0.1:1080/WebTours/index.htm";

    private static final String ITINERARY_URL =
            "http://127.0.0.1:1080/cgi-bin/itinerary.pl";

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(15));
    }

    @Test
    @DisplayName(
        "PT-002 - Vérifier l'absence de données privées sans authentification"
    )
    void shouldNotExposeBookingDetailsWithoutAuthentication()
            throws IOException {

        // 1. Ouvrir WebTours sans authentification
        driver.get(HOME_URL);

        // 2. Vérifier l'absence de cookie utilisateur
        Cookie userCookie =
                driver.manage().getCookieNamed("MTUserInfo");

        assertNull(
                userCookie,
                "Le test doit commencer sans session utilisateur."
        );

        // 3. Accéder directement à itinerary.pl
        driver.get(ITINERARY_URL);

        // 4. Attendre le chargement du document
        WebElement body = wait.until(d -> {

            List<WebElement> elements =
                    d.findElements(By.tagName("body"));

            return elements.isEmpty() ? null : elements.get(0);
        });

        // 5. Lire le contenu réellement affiché
        String pageTitle = driver.getTitle();
        String pageText = body.getText();

        System.out.println("Titre obtenu : " + pageTitle);
        System.out.println("Contenu affiché : " + pageText);

        // 6. Vérifier que la page Itinerary est chargée
        assertTrue(
                pageText.contains("Itinerary"),
                "La page Itinerary n'a pas été chargée."
        );

        // 7. Rechercher les informations privées
        String[] sensitiveInformation = {
            "Flight Transaction Summary",
            "Invoice sent to:",
            "Total Charge:",
            "Flight Details:",
            "QA Selenium"
        };

        boolean sensitiveDataExposed = false;

        for (String information : sensitiveInformation) {

            if (pageText.contains(information)) {

                sensitiveDataExposed = true;

                System.out.println(
                        "INFORMATION PRIVÉE POTENTIELLEMENT EXPOSÉE : "
                        + information
                );
            }
        }

        // 8. Vérifier la présence de réservations
        List<WebElement> reservationCheckboxes =
                driver.findElements(
                        By.cssSelector("input[type='checkbox']")
                );

        boolean reservationsDisplayed =
                !reservationCheckboxes.isEmpty();

        // 9. Capturer une preuve si des données sont exposées
        if (sensitiveDataExposed || reservationsDisplayed) {

            Path screenshotDirectory =
                    Path.of("target", "screenshots");

            Files.createDirectories(screenshotDirectory);

            File screenshot =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.FILE);

            Path destination =
                    screenshotDirectory.resolve(
                            "PT-002-sensitive-data-exposure.png"
                    );

            Files.copy(
                    screenshot.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println(
                    "Capture : " + destination.toAbsolutePath()
            );
        }

        // 10. Vérifier qu'aucune réservation privée n'est visible
        assertFalse(
                sensitiveDataExposed,
                "ALERTE : des informations privées sont visibles "
                + "sans authentification."
        );

        assertFalse(
                reservationsDisplayed,
                "ALERTE : des réservations sont visibles "
                + "sans authentification."
        );

        // 11. Résultat
        System.out.println(
                "PT-002 : Aucune donnée de réservation privée exposée."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
