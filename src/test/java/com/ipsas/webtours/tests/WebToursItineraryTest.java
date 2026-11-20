
package com.ipsas.webtours.tests;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

public class WebToursItineraryTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL =
            "http://127.0.0.1:1080/WebTours/index.htm";

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(20));
    }

    @Test
    void shouldDisplayUserItinerary() {

        // 1. Récupérer les identifiants
        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");

        assertNotNull(username,
                "WEBTOURS_USERNAME est manquant.");

        assertNotNull(password,
                "WEBTOURS_PASSWORD est manquant.");

        // 2. Ouvrir WebTours
        driver.get(BASE_URL);

        // 3. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 4. Accéder à la frame navbar
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 5. Saisir les identifiants
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        ).sendKeys(username);

        driver.findElement(By.name("password"))
                .sendKeys(password);

        // 6. Cliquer sur Login
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='login']"
                )
        ).click();

        // 7. Vérifier la connexion
        driver.switchTo().defaultContent();

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        String welcomeMessage =
                "Welcome, " + username
                + ", to the Web Tours reservation pages.";

        wait.until(d ->
                d.findElement(By.tagName("body"))
                        .getText()
                        .contains(welcomeMessage)
        );

        // 8. Revenir au document principal
        driver.switchTo().defaultContent();

        // 9. Accéder à la navigation
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 10. Cliquer sur Itinerary
        WebElement itineraryLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=itinerary']"
                        )
                )
        );

        itineraryLink.click();

        // 11. Revenir au document principal
        driver.switchTo().defaultContent();

        // 12. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 13. Accéder à la frame info
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 14. Vérifier le titre du document dans info
        String actualTitle = wait.until(d -> {

            Object title = ((JavascriptExecutor) d)
                    .executeScript("return document.title;");

            if (title == null) {
                return null;
            }

            String value = title.toString();

            return value.equals("Flights List")
                    ? value : null;
        });

        assertEquals(
                "Flights List",
                actualTitle,
                "Le titre du document Itinerary est incorrect."
        );

        // 15. Vérifier le titre principal de l'itinéraire
        WebElement heading = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("h1")
                )
        );

        assertEquals(
                "Itinerary",
                heading.getText().trim(),
                "Le titre Itinerary est absent."
        );

        // 16. Récupérer le contenu de l'itinéraire
        WebElement itineraryBody = driver.findElement(
                By.tagName("body")
        );

        String itineraryText = itineraryBody.getText();

        // 17. Vérifier le passager
        assertTrue(
                itineraryText.contains("QA Selenium"),
                "Le passager QA Selenium n'est pas affiché."
        );

        // 18. Vérifier le trajet
        assertTrue(
                itineraryText.contains("leaves Denver"),
                "La ville de départ Denver est absente."
        );

        assertTrue(
                itineraryText.contains("for London"),
                "La destination London est absente."
        );

        // 19. Vérifier les détails du vol
        assertTrue(
                itineraryText.contains("Flight Details:"),
                "Les détails du vol sont absents."
        );

        // 20. Vérifier le montant de réservation
        assertTrue(
                itineraryText.contains("Total Charge:"),
                "Le montant total est absent."
        );

        // 21. Vérifier la présence des réservations
        List<WebElement> reservations = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        );

        assertFalse(
                reservations.isEmpty(),
                "Aucune réservation n'est affichée."
        );

        // 22. Afficher le résultat
        System.out.println(
                "FT-007 : Consultation de l'itinéraire réussie."
        );

        System.out.println(
                "Titre du document : " + actualTitle
        );

        System.out.println(
                "Passager : QA Selenium"
        );

        System.out.println(
                "Trajet : Denver - London"
        );

        System.out.println(
                "Nombre de réservations : " + reservations.size()
        );

        System.out.println(
                "Détails et montant affichés."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
