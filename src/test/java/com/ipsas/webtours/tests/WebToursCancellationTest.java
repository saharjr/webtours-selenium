
package com.ipsas.webtours.tests;

import java.time.Duration;
import java.util.ArrayList;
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
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

public class WebToursCancellationTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL =
            "http://127.0.0.1:1080/WebTours/index.htm";

    private static final By CHECKBOXES =
            By.cssSelector("input[type='checkbox']");

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(
                driver, Duration.ofSeconds(20));
    }

    @Test
    void shouldCancelSelectedReservation() {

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

        // 5. Se connecter
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        ).sendKeys(username);

        driver.findElement(By.name("password"))
                .sendKeys(password);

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

        // 8. Cliquer sur Itinerary
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "a[href='welcome.pl?page=itinerary']"
                        )
                )
        ).click();

        // 9. Accéder à la frame info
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

        // 10. Compter les réservations initiales
        int initialTotal =
                driver.findElements(CHECKBOXES).size();

        assertTrue(
                initialTotal > 0,
                "Aucune réservation disponible pour le test."
        );

        // 11. Chercher la réservation QA Selenium
        List<WebElement> targetBookings =
                findTargetBookingCheckboxes();

        assertFalse(
                targetBookings.isEmpty(),
                "La réservation QA Selenium, Denver-London, est absente."
        );

        int initialTargetCount = targetBookings.size();

        // 12. Sélectionner une seule réservation
        WebElement selectedReservation =
                targetBookings.get(0);

        selectedReservation.click();

        assertTrue(
                selectedReservation.isSelected(),
                "La réservation n'a pas été sélectionnée."
        );

        // 13. Vérifier que les autres réservations
        // ne sont pas sélectionnées
        for (WebElement checkbox :
                driver.findElements(CHECKBOXES)) {

            if (!checkbox.equals(selectedReservation)) {
                assertFalse(
                        checkbox.isSelected(),
                        "Une autre réservation est sélectionnée."
                );
            }
        }

        // 14. Cliquer sur Cancel Selected
        // Ne jamais utiliser removeAllFlights
        WebElement cancelButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='removeFlights']"
                        )
                )
        );

        cancelButton.click();

        // 15. Attendre la mise à jour de l'itinéraire
        wait.until(d -> {

            String currentText =
                    d.findElement(By.tagName("body")).getText();

            int currentTotal =
                    d.findElements(CHECKBOXES).size();

            return currentTotal == initialTotal - 1
                    || currentText.contains(
                            "Unfortunately, we could not delete"
                    );
        });

        // 16. Lire le nouvel itinéraire
        String updatedText = driver.findElement(
                By.tagName("body")
        ).getText();

        // 17. Vérifier l'absence d'erreur serveur
        assertFalse(
                updatedText.contains(
                        "Unfortunately, we could not delete"
                ),
                "WebTours a signalé une erreur lors de l'annulation."
        );

        // 18. Vérifier la diminution du nombre de réservations
        int updatedTotal =
                driver.findElements(CHECKBOXES).size();

        assertEquals(
                initialTotal - 1,
                updatedTotal,
                "Une seule réservation devait être supprimée."
        );

        // 19. Vérifier la diminution du nombre
        // de réservations ciblées
        int updatedTargetCount =
                findTargetBookingCheckboxes().size();

        assertEquals(
                initialTargetCount - 1,
                updatedTargetCount,
                "La réservation ciblée n'a pas été annulée."
        );

        // 20. Afficher le résultat
        System.out.println(
                "FT-008 : Annulation de réservation réussie."
        );

        System.out.println(
                "Réservations avant : " + initialTotal
        );

        System.out.println(
                "Réservations après : " + updatedTotal
        );

        System.out.println(
                "Réservations QA Selenium restantes : "
                        + updatedTargetCount
        );
    }

    /*
     * Identifie les réservations du passager QA Selenium
     * dont le trajet est Denver -> London.
     *
     * La case à cocher appartient à la première ligne du ticket.
     * La ligne suivante contient les détails du vol.
     */
    private List<WebElement> findTargetBookingCheckboxes() {

        List<WebElement> matchingBookings =
                new ArrayList<>();

        List<WebElement> checkboxes =
                driver.findElements(CHECKBOXES);

        for (WebElement checkbox : checkboxes) {

            WebElement bookingRow =
                    checkbox.findElement(
                            By.xpath("./ancestor::tr[1]")
                    );

            String passengerInformation =
                    bookingRow.getText();

            List<WebElement> nextRows =
                    bookingRow.findElements(
                            By.xpath("./following-sibling::tr[1]")
                    );

            String flightInformation = "";

            if (!nextRows.isEmpty()) {
                flightInformation =
                        nextRows.get(0).getText();
            }

            String completeInformation =
                    passengerInformation + " "
                    + flightInformation;

            if (passengerInformation.contains("QA Selenium")
                    && completeInformation.contains("Denver")
                    && completeInformation.contains("London")) {

                matchingBookings.add(checkbox);
            }
        }

        return matchingBookings;
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
