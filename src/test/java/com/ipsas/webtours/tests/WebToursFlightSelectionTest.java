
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
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

public class WebToursFlightSelectionTest {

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
    void shouldSelectFlightAndDisplayPaymentDetails() {

        // 1. Récupérer les identifiants
        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");

        assertNotNull(username,
                "WEBTOURS_USERNAME est manquant.");

        assertNotNull(password,
                "WEBTOURS_PASSWORD est manquant.");

        // 2. Ouvrir WebTours
        driver.get(BASE_URL);

        // 3. Accéder à body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 4. Accéder à navbar
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 5. S'authentifier
        driver.findElement(By.name("username")).sendKeys(username);
        driver.findElement(By.name("password")).sendKeys(password);

        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='login']"
                )
        ).click();

        // 6. Vérifier la connexion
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

        // 7. Revenir à la navigation
        driver.switchTo().defaultContent();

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

        // 8. Accéder à Search Flights
        WebElement flightsLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=search']"
                        )
                )
        );

        flightsLink.click();

        // 9. Accéder au formulaire de recherche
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

        // 10. Sélectionner Denver
        new Select(
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.name("depart")
                        )
                )
        ).selectByVisibleText("Denver");

        // 11. Sélectionner London
        new Select(
                driver.findElement(By.name("arrive"))
        ).selectByVisibleText("London");

        // 12. Récupérer la date proposée
        String departureDate = driver.findElement(
                By.name("departDate")
        ).getAttribute("value");

        assertNotNull(departureDate);
        assertFalse(departureDate.isBlank());

        // 13. Définir un passager
        WebElement passengers =
                driver.findElement(By.name("numPassengers"));

        passengers.clear();
        passengers.sendKeys("1");

        // 14. Sélectionner Coach
        driver.findElement(
                By.cssSelector(
                        "input[name='seatType'][value='Coach']"
                )
        ).click();

        // 15. Conserver None comme préférence
        driver.findElement(
                By.cssSelector(
                        "input[name='seatPref'][value='None']"
                )
        ).click();

        // 16. Lancer la recherche
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='findFlights']"
                )
        ).click();

        // 17. Vérifier les quatre vols
        wait.until(d ->
                d.findElements(
                        By.cssSelector(
                                "input[type='radio'][name='outboundFlight']"
                        )
                ).size() == 4
        );

        List<WebElement> flights = driver.findElements(
                By.cssSelector(
                        "input[type='radio'][name='outboundFlight']"
                )
        );

        assertEquals(4, flights.size());

        // 18. Sélectionner le deuxième vol proposé
        WebElement selectedFlight = flights.get(1);

        selectedFlight.click();

        assertTrue(
                selectedFlight.isSelected(),
                "Le vol doit être sélectionné."
        );

        // Conserver la valeur du vol choisi
        String selectedFlightValue =
                selectedFlight.getAttribute("value");

        assertNotNull(selectedFlightValue);
        assertFalse(selectedFlightValue.isBlank());

        // 19. Continuer vers les détails de réservation
        WebElement reserveButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='reserveFlights']"
                        )
                )
        );

        reserveButton.click();

        // 20. Vérifier le titre de la page
        String actualTitle = wait.until(d -> {

            Object title = ((JavascriptExecutor) d)
                    .executeScript("return document.title;");

            if (title == null) {
                return null;
            }

            String value = title.toString();

            return value.equals("Flight Reservation")
                    ? value : null;
        });

        assertEquals("Flight Reservation", actualTitle);

        // 21. Vérifier le formulaire de paiement
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("creditCard")
                )
        );

        assertTrue(
                driver.findElement(By.name("firstName")).isDisplayed()
        );

        assertTrue(
                driver.findElement(By.name("lastName")).isDisplayed()
        );

        assertTrue(
                driver.findElement(By.name("address1")).isDisplayed()
        );

        assertTrue(
                driver.findElement(By.name("expDate")).isDisplayed()
        );

        // 22. Vérifier que le vol choisi a été conservé
        String actualFlightValue = driver.findElement(
                By.name("outboundFlight")
        ).getAttribute("value");

        assertEquals(
                selectedFlightValue,
                actualFlightValue,
                "Le vol sélectionné n'a pas été conservé."
        );

        // 23. Vérifier le bouton de confirmation
        assertTrue(
                driver.findElement(By.name("buyFlights")).isDisplayed()
        );

        System.out.println(
                "FT-005 : Vol sélectionné avec succès."
        );

        System.out.println(
                "Titre : " + actualTitle
        );

        System.out.println(
                "Vol sélectionné : " + selectedFlightValue
        );

        System.out.println(
                "Date de départ : " + departureDate
        );

        System.out.println(
                "Payment Details affiché."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
