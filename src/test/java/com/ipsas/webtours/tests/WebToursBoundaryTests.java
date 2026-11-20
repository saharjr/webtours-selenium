
package com.ipsas.webtours.tests;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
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

@Tag("BT")
public class WebToursBoundaryTests {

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

    // ==================================================
    // BT-001 : Limites Username et Password
    // ==================================================

    @Test
    @DisplayName("BT-001 - Limites des champs Login")
    void shouldRespectLoginFieldMaximumLength() {

        driver.get(BASE_URL);

        switchToFrame("body");
        switchToFrame("navbar");

        // Username : maximum 14 caractères
        verifyMaximumLength(
                By.name("username"),
                14,
                "U"
        );

        // Password : maximum 14 caractères
        verifyMaximumLength(
                By.name("password"),
                14,
                "P"
        );

        System.out.println(
                "BT-001 : Limites Username et Password respectées."
        );
    }

    // ==================================================
    // BT-002 : Limites dates et nombre de passagers
    // ==================================================

    @Test
    @DisplayName("BT-002 - Limites du formulaire de recherche")
    void shouldRespectFlightSearchFieldMaximumLength() {

        loginAndOpenFlightSearch();

        // Departure Date : maximum 10 caractères
        verifyMaximumLength(
                By.name("departDate"),
                10,
                "1"
        );

        // Return Date : maximum 10 caractères
        verifyMaximumLength(
                By.name("returnDate"),
                10,
                "2"
        );

        // Number of Passengers : maximum 8 caractères
        verifyMaximumLength(
                By.name("numPassengers"),
                8,
                "3"
        );

        System.out.println(
                "BT-002 : Limites du formulaire de recherche respectées."
        );
    }

    // ==================================================
    // BT-003 : Limites des informations de paiement
    // ==================================================

    @Test
    @DisplayName("BT-003 - Limites des champs de paiement")
    void shouldRespectPaymentFieldMaximumLength() {

        loginAndOpenPaymentForm();

        // Credit Card : maximum 20 caractères
        verifyMaximumLength(
                By.name("creditCard"),
                20,
                "4"
        );

        // Expiration Date : maximum 5 caractères
        verifyMaximumLength(
                By.name("expDate"),
                5,
                "5"
        );

        System.out.println(
                "BT-003 : Limites des champs de paiement respectées."
        );
    }

    // ==================================================
    // Méthode commune de vérification des limites
    // ==================================================

    private void verifyMaximumLength(
            By locator,
            int expectedMaximum,
            String character) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        locator
                )
        );

        // Vérifier l'attribut HTML maxlength
        String actualMaximum =
                field.getAttribute("maxlength");

        assertEquals(
                String.valueOf(expectedMaximum),
                actualMaximum,
                "La valeur maxlength est incorrecte pour : "
                        + locator
        );

        // Saisir une valeur dépassant la limite
        field.clear();

        field.sendKeys(
                character.repeat(expectedMaximum + 1)
        );

        // Récupérer la valeur réellement acceptée
        String actualValue =
                field.getDomProperty("value");

        assertNotNull(actualValue);

        // Vérifier le blocage de la saisie supplémentaire
        assertEquals(
                expectedMaximum,
                actualValue.length(),
                "Le navigateur n'a pas respecté la limite "
                        + expectedMaximum + " pour " + locator
        );

        System.out.println(
                locator + " : maximum "
                        + expectedMaximum + " caractères vérifié."
        );
    }

    // ==================================================
    // Connexion et navigation vers Search Flights
    // ==================================================

    private void loginAndOpenFlightSearch() {

        String username =
                System.getenv("WEBTOURS_USERNAME");

        String password =
                System.getenv("WEBTOURS_PASSWORD");

        assertNotNull(username,
                "WEBTOURS_USERNAME est manquant.");

        assertNotNull(password,
                "WEBTOURS_PASSWORD est manquant.");

        driver.get(BASE_URL);

        switchToFrame("body");
        switchToFrame("navbar");

        driver.findElement(By.name("username"))
                .sendKeys(username);

        driver.findElement(By.name("password"))
                .sendKeys(password);

        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='login']"
                )
        ).click();

        // Vérifier la connexion
        driver.switchTo().defaultContent();

        switchToFrame("body");
        switchToFrame("info");

        String welcomeMessage =
                "Welcome, " + username
                + ", to the Web Tours reservation pages.";

        wait.until(d ->
                d.findElement(By.tagName("body"))
                        .getText()
                        .contains(welcomeMessage)
        );

        // Ouvrir Search Flights
        driver.switchTo().defaultContent();

        switchToFrame("body");
        switchToFrame("navbar");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=search']"
                        )
                )
        ).click();

        driver.switchTo().defaultContent();

        switchToFrame("body");
        switchToFrame("info");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("departDate")
                )
        );
    }

    // ==================================================
    // Navigation jusqu'au formulaire Payment Details
    // ==================================================

    private void loginAndOpenPaymentForm() {

        loginAndOpenFlightSearch();

        // Départ Denver
        new Select(
                driver.findElement(By.name("depart"))
        ).selectByVisibleText("Denver");

        // Arrivée London
        new Select(
                driver.findElement(By.name("arrive"))
        ).selectByVisibleText("London");

        // Un passager
        WebElement passengers =
                driver.findElement(By.name("numPassengers"));

        passengers.clear();
        passengers.sendKeys("1");

        // Préférence None
        driver.findElement(
                By.cssSelector(
                        "input[name='seatPref'][value='None']"
                )
        ).click();

        // Classe Coach
        driver.findElement(
                By.cssSelector(
                        "input[name='seatType'][value='Coach']"
                )
        ).click();

        // Rechercher les vols
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='findFlights']"
                )
        ).click();

        wait.until(d ->
                d.findElements(
                        By.cssSelector(
                                "input[type='radio'][name='outboundFlight']"
                        )
                ).size() == 4
        );

        // Sélectionner un vol
        driver.findElement(
                By.cssSelector(
                        "input[type='radio'][name='outboundFlight']"
                )
        ).click();

        // Accéder à Payment Details
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='reserveFlights']"
                )
        ).click();

        // Vérifier que le formulaire est accessible
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("creditCard")
                )
        );
    }

    // ==================================================
    // Gestion des frames
    // ==================================================

    private void switchToFrame(String frameName) {

        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name(frameName)
                )
        );
    }

    // ==================================================
    // Fermeture du navigateur
    // ==================================================

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
