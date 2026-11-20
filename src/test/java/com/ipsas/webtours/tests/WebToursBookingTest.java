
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
import org.openqa.selenium.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

public class WebToursBookingTest {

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
    void shouldCompleteFlightReservation() {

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

        // 8. Revenir à la navigation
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

        // 9. Accéder à Search Flights
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=search']"
                        )
                )
        ).click();

        // 10. Accéder au formulaire de recherche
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

        // 11. Sélectionner Denver
        new Select(
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.name("depart")
                        )
                )
        ).selectByVisibleText("Denver");

        // 12. Sélectionner London
        new Select(
                driver.findElement(By.name("arrive"))
        ).selectByVisibleText("London");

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

        // 15. Sélectionner None
        driver.findElement(
                By.cssSelector(
                        "input[name='seatPref'][value='None']"
                )
        ).click();

        // 16. Rechercher les vols
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='findFlights']"
                )
        ).click();

        // 17. Attendre les quatre propositions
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

        // 18. Sélectionner le premier vol
        WebElement selectedFlight = flights.get(0);

        String flightValue =
                selectedFlight.getAttribute("value");

        selectedFlight.click();

        assertTrue(selectedFlight.isSelected(),
                "Le vol doit être sélectionné.");

        // 19. Accéder à Payment Details
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='reserveFlights']"
                        )
                )
        ).click();

        // 20. Vérifier le titre Flight Reservation
        String paymentTitle = wait.until(d -> {

            Object title = ((JavascriptExecutor) d)
                    .executeScript("return document.title;");

            return title != null
                    && title.toString().equals("Flight Reservation")
                    ? title.toString() : null;
        });

        assertEquals("Flight Reservation", paymentTitle);

        // 21. Remplir les coordonnées du client
        fillField("firstName", "QA");
        fillField("lastName", "Selenium");
        fillField("address1", "10 Test Street");
        fillField("address2", "Test City");
        fillField("pass1", "QA Selenium");

        // 22. Utiliser des données bancaires fictives
        fillField("creditCard", "1234567890123456");
        fillField("expDate", "12/30");

        // 23. Ne pas sauvegarder les données de carte
        WebElement saveCard =
                driver.findElement(By.name("saveCC"));

        if (saveCard.isSelected()) {
            saveCard.click();
        }

        assertFalse(
                saveCard.isSelected(),
                "La carte ne doit pas être sauvegardée."
        );

        // 24. Confirmer la réservation
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='buyFlights']"
                        )
                )
        ).click();

        // 25. Revenir au document principal
        driver.switchTo().defaultContent();

        // 26. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 27. Accéder à la frame info qui contient la facture
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 28. Attendre le titre du document de facture
        String invoiceTitle;

        try {

            invoiceTitle = wait.until(d -> {

                Object title = ((JavascriptExecutor) d)
                        .executeScript("return document.title;");

                if (title == null) {
                    return null;
                }

                String value = title.toString();

                return value.equals("Reservation Made!")
                        ? value : null;
            });

        } catch (TimeoutException e) {

            Object currentTitle =
                    ((JavascriptExecutor) driver)
                            .executeScript("return document.title;");

            String currentBody =
                    driver.findElement(By.tagName("body"))
                            .getText();

            throw new AssertionError(
                    "La facture n'a pas été détectée. "
                    + "Titre actuel : " + currentTitle
                    + " | Contenu : " + currentBody,
                    e
            );
        }

        assertEquals(
                "Reservation Made!",
                invoiceTitle
        );

        // 29. Vérifier le message de confirmation
        WebElement invoiceBody = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        String invoiceText = invoiceBody.getText();

        assertTrue(
                invoiceText.contains(
                        "Thank you for booking through Web Tours."
                ),
                "Le message de confirmation est absent."
        );

        // 30. Vérifier la présence de la facture
        assertTrue(
                invoiceText.contains("Invoice"),
                "La facture n'est pas affichée."
        );

        // 31. Vérifier le trajet réservé
        assertTrue(
                invoiceText.contains("Denver to London"),
                "Le trajet Denver - London est absent."
        );

        // 32. Afficher les résultats
        System.out.println(
                "FT-006 : Réservation effectuée avec succès."
        );

        System.out.println(
                "Titre : " + invoiceTitle
        );

        System.out.println(
                "Vol réservé : " + flightValue
        );

        System.out.println(
                "Facture affichée et confirmation reçue."
        );
    }

    // Méthode permettant de remplir les champs
    private void fillField(String fieldName, String value) {

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name(fieldName)
                )
        );

        field.clear();
        field.sendKeys(value);
    }

    // Fermeture du navigateur après le test
    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
