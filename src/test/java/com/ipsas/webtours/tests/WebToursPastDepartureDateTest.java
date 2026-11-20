
package com.ipsas.webtours.tests;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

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

import static org.junit.jupiter.api.Assertions.*;

@Tag("BT")
public class WebToursPastDepartureDateTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL =
        "http://127.0.0.1:1080/WebTours/index.htm";

    private static final By FLIGHTS =
        By.cssSelector(
            "input[type='radio'][name='outboundFlight']"
        );

    @BeforeEach
    void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(
            driver, Duration.ofSeconds(15)
        );
    }

    @Test
    void shouldRejectPastDepartureDate() throws IOException {

        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");

        assertNotNull(username, "Username manquant.");
        assertNotNull(password, "Password manquant.");

        // 1. Calculer la date d'hier
        String pastDate = LocalDate.now()
            .minusDays(1)
            .format(DateTimeFormatter.ofPattern(
                "MM/dd/yyyy", Locale.US
            ));

        System.out.println("Date testée : " + pastDate);

        // 2. Ouvrir WebTours
        driver.get(BASE_URL);

        switchFrame("body");
        switchFrame("navbar");

        // 3. Connexion
        driver.findElement(By.name("username"))
            .sendKeys(username);

        driver.findElement(By.name("password"))
            .sendKeys(password);

        driver.findElement(By.cssSelector(
            "input[type='image'][name='login']"
        )).click();

        // 4. Vérifier la connexion
        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("info");

        String welcome =
            "Welcome, " + username
            + ", to the Web Tours reservation pages.";

        wait.until(d ->
            d.findElement(By.tagName("body"))
                .getText().contains(welcome)
        );

        // 5. Accéder à Search Flights
        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("navbar");

        driver.findElement(By.cssSelector(
            "a[href='welcome.pl?page=search']"
        )).click();

        driver.switchTo().defaultContent();

        switchFrame("body");
        switchFrame("info");

        // 6. Configurer le trajet
        new Select(
            driver.findElement(By.name("depart"))
        ).selectByVisibleText("Denver");

        new Select(
            driver.findElement(By.name("arrive"))
        ).selectByVisibleText("London");

        // 7. Saisir la date passée
        WebElement dateField =
            driver.findElement(By.name("departDate"));

        dateField.clear();
        dateField.sendKeys(pastDate);

        // 8. Un passager
        WebElement passengers =
            driver.findElement(By.name("numPassengers"));

        passengers.clear();
        passengers.sendKeys("1");

        // 9. Choisir Coach et None
        driver.findElement(By.cssSelector(
            "input[name='seatType'][value='Coach']"
        )).click();

        driver.findElement(By.cssSelector(
            "input[name='seatPref'][value='None']"
        )).click();

        // 10. Soumettre uniquement la recherche
        driver.findElement(By.cssSelector(
            "input[type='image'][name='findFlights']"
        )).click();

        // 11. Attendre les résultats ou une erreur
        wait.until(d -> {

            boolean flightsDisplayed =
                !d.findElements(FLIGHTS).isEmpty();

            String text = d.findElement(
                By.tagName("body")
            ).getText().toLowerCase();

            boolean errorDisplayed =
                text.contains("invalid")
                || text.contains("error")
                || text.contains("past")
                || text.contains("cannot")
                || text.contains("must be");

            return flightsDisplayed || errorDisplayed;
        });

        // 12. Examiner la réponse
        List<WebElement> flights =
            driver.findElements(FLIGHTS);

        String response =
            driver.findElement(By.tagName("body")).getText();

        System.out.println("Réponse WebTours :");
        System.out.println(response);

        // 13. Capturer une preuve si les vols sont affichés
        if (!flights.isEmpty()) {
            saveScreenshot(
                "BT-004-past-departure-date.png"
            );
        }

        // 14. Vérifier le refus
        assertTrue(
            flights.isEmpty(),
            "BT-004 : WebTours accepte une date "
            + "de départ passée. Nombre de vols : "
            + flights.size()
        );

        String lowerResponse = response.toLowerCase();

        assertTrue(
            lowerResponse.contains("invalid")
            || lowerResponse.contains("error")
            || lowerResponse.contains("past")
            || lowerResponse.contains("cannot")
            || lowerResponse.contains("must be"),
            "Aucun message explicite de validation."
        );

        System.out.println(
            "BT-004 : Date passée correctement refusée."
        );
    }

    private void switchFrame(String name) {

        wait.until(
            ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                By.name(name)
            )
        );
    }

    private void saveScreenshot(String filename)
        throws IOException {

        Path directory = Path.of(
            "target", "screenshots"
        );

        Files.createDirectories(directory);

        File screenshot =
            ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);

        Files.copy(
            screenshot.toPath(),
            directory.resolve(filename),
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
