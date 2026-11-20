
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
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.openqa.selenium.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

@Tag("BT")
public class WebToursPassengerBoundaryTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL =
            "http://127.0.0.1:1080/WebTours/index.htm";

    private static final By FLIGHT_OPTIONS =
            By.cssSelector(
                    "input[type='radio'][name='outboundFlight']"
            );

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(15));
    }

    // ==========================================
    // BT-001 : Zéro passager
    // ==========================================

    @Test
    @DisplayName("BT-001 - Refuser zéro passager")
    void shouldRejectZeroPassengers() throws IOException {

        verifyInvalidPassengerCount(
                "0",
                "BT-001",
                "BT-001-zero-passengers.png"
        );
    }

    // ==========================================
    // BT-002 : Nombre négatif
    // ==========================================

    @Test
    @DisplayName("BT-002 - Refuser un nombre négatif")
    void shouldRejectNegativePassengers() throws IOException {

        verifyInvalidPassengerCount(
                "-1",
                "BT-002",
                "BT-002-negative-passengers.png"
        );
    }



@Test
@DisplayName("BT-003 - Refuser une valeur non numérique")
void shouldRejectNonNumericPassengers() throws IOException {

    verifyInvalidPassengerCount(
            "abc",
            "BT-003",
            "BT-003-nonnumeric-passengers.png"
    );
}


    // ==========================================
    // Test commun
    // ==========================================

    private void verifyInvalidPassengerCount(
            String passengerCount,
            String testId,
            String screenshotName) throws IOException {

        // 1. Récupérer les identifiants
        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");

        assertNotNull(username,
                "WEBTOURS_USERNAME est manquant.");

        assertNotNull(password,
                "WEBTOURS_PASSWORD est manquant.");

        // 2. Ouvrir WebTours
        driver.get(BASE_URL);

        // 3. Accéder à body/navbar
        switchFrame("body");
        switchFrame("navbar");

        // 4. Se connecter
        driver.findElement(By.name("username"))
                .sendKeys(username);

        driver.findElement(By.name("password"))
                .sendKeys(password);

        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='login']"
                )
        ).click();

        // 5. Vérifier l'authentification
        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("info");

        String welcomeMessage =
                "Welcome, " + username
                + ", to the Web Tours reservation pages.";

        wait.until(d ->
                d.findElement(By.tagName("body"))
                        .getText()
                        .contains(welcomeMessage)
        );

        // 6. Ouvrir Search Flights
        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("navbar");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=search']"
                        )
                )
        ).click();

        // 7. Accéder au formulaire de recherche
        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("info");

        // 8. Choisir Denver
        new Select(
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.name("depart")
                        )
                )
        ).selectByVisibleText("Denver");

        // 9. Choisir London
        new Select(
                driver.findElement(By.name("arrive"))
        ).selectByVisibleText("London");

        // 10. Vérifier la limite HTML
        WebElement passengerField =
                driver.findElement(By.name("numPassengers"));

        assertEquals(
                "8",
                passengerField.getAttribute("maxlength")
        );

        // 11. Saisir la valeur invalide
        passengerField.clear();
        passengerField.sendKeys(passengerCount);

        assertEquals(
                passengerCount,
                passengerField.getDomProperty("value")
        );

        // 12. Configurer le siège
        driver.findElement(
                By.cssSelector(
                        "input[name='seatType'][value='Coach']"
                )
        ).click();

        driver.findElement(
                By.cssSelector(
                        "input[name='seatPref'][value='None']"
                )
        ).click();

        // 13. Soumettre uniquement la recherche
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='findFlights']"
                )
        ).click();

        // 14. Attendre le remplacement de l'ancien formulaire
        try {
            wait.until(
                    ExpectedConditions.stalenessOf(passengerField)
            );
        } catch (TimeoutException ignored) {
            // Le formulaire peut être conservé
            // si une validation côté client bloque la soumission.
        }

        // 15. Examiner la réponse
        WebElement responseBody = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        String responseText = responseBody.getText();

        List<WebElement> flights =
                driver.findElements(FLIGHT_OPTIONS);

        int flightCount = flights.size();

        // 16. Enregistrer une preuve
        saveScreenshot(screenshotName);

        System.out.println(testId);
        System.out.println("Valeur testée : " + passengerCount);
        System.out.println("Vols proposés : " + flightCount);
        System.out.println("Réponse WebTours : " + responseText);

        // 17. Distinguer refus réel et acceptation
        assertTrue(
                flights.isEmpty(),
                testId + " : WebTours a accepté "
                + passengerCount + " passager(s) "
                + "et affiché " + flightCount
                + " propositions de vols."
        );

        // 18. Vérifier qu'un message de validation existe
        String lowerResponse = responseText.toLowerCase();

        boolean validationMessage =
                lowerResponse.contains("invalid")
                || lowerResponse.contains("error")
                || lowerResponse.contains("must")
                || lowerResponse.contains("please enter")
                || lowerResponse.contains("passenger");

        assertTrue(
                validationMessage,
                testId + " : aucune proposition de vol, "
                + "mais aucun message de validation explicite."
        );

        System.out.println(
                testId + " : valeur invalide correctement refusée."
        );
    }

    // ==========================================
    // Gestion des frames
    // ==========================================

    private void switchFrame(String name) {

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name(name)
                )
        );
    }

    // ==========================================
    // Capture d'écran
    // ==========================================

    private void saveScreenshot(String fileName)
            throws IOException {

        Path directory =
                Path.of("target", "screenshots");

        Files.createDirectories(directory);

        File screenshot =
                ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.FILE);

        Files.copy(
                screenshot.toPath(),
                directory.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
