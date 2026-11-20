
package com.ipsas.webtours.tests;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

public class WebToursFlightSearchTest {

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
                driver, Duration.ofSeconds(15));
    }

    @Test
    void shouldSearchFlightsSuccessfully() {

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

        // 8. Revenir à la frame principale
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

        // 10. Cliquer sur Search Flights
        WebElement flightsLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=search']"
                        )
                )
        );

        flightsLink.click();

        // 11. Accéder à la nouvelle frame body
        driver.switchTo().defaultContent();

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 12. Accéder à la frame info
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 13. Sélectionner la ville de départ
        WebElement departField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("depart")
                )
        );

        new Select(departField).selectByVisibleText("Denver");

        // 14. Sélectionner la ville d'arrivée
        WebElement arriveField =
                driver.findElement(By.name("arrive"));

        new Select(arriveField).selectByVisibleText("London");

        // 15. Vérifier les dates proposées par WebTours
        String departureDate = driver.findElement(
                By.name("departDate")
        ).getAttribute("value");

        String returnDate = driver.findElement(
                By.name("returnDate")
        ).getAttribute("value");

        assertNotNull(departureDate);
        assertFalse(departureDate.isBlank());

        assertNotNull(returnDate);
        assertFalse(returnDate.isBlank());

        // 16. Définir le nombre de passagers
        WebElement passengers =
                driver.findElement(By.name("numPassengers"));

        passengers.clear();
        passengers.sendKeys("1");

        // 17. Choisir la préférence None
        driver.findElement(
                By.cssSelector(
                        "input[name='seatPref'][value='None']"
                )
        ).click();

        // 18. Choisir la classe Coach
        driver.findElement(
                By.cssSelector(
                        "input[name='seatType'][value='Coach']"
                )
        ).click();

        // 19. Vérifier que le trajet est aller simple
        WebElement roundtrip =
                driver.findElement(By.name("roundtrip"));

        assertFalse(
                roundtrip.isSelected(),
                "Le trajet doit être un aller simple."
        );

        // 20. Lancer la recherche
        WebElement searchButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='findFlights']"
                        )
                )
        );

        searchButton.click();

        // 21. Attendre les quatre propositions de vols
        wait.until(d ->
                d.findElements(By.name("outboundFlight")).size() == 4
        );

        // 22. Vérifier le résultat de recherche
        String resultsText = driver.findElement(
                By.tagName("body")
        ).getText();

        assertTrue(
                resultsText.contains(
                        "Flight departing from Denver to London on "
                                + departureDate
                ),
                "Le trajet Denver - London n'apparaît pas."
        );

        // 23. Vérifier le nombre de vols proposés
        List<WebElement> flights =
                driver.findElements(By.name("outboundFlight"));

        assertEquals(
                4,
                flights.size(),
                "Quatre vols doivent être proposés."
        );

        System.out.println(
                "FT-004 : Recherche Denver - London réussie."
        );

        System.out.println(
                "Date de départ : " + departureDate
        );

        System.out.println(
                "Nombre de vols proposés : " + flights.size()
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
