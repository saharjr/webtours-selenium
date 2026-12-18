package com.ipsas.webtours.tests;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WebToursItineraryTest {
    private static final String BASE_URL = "http://127.0.0.1:1080/WebTours/index.htm";
    private static final By BOXES = By.cssSelector("input[type='checkbox']");
    private final String lastName = "FT" + UUID.randomUUID().toString().substring(0, 8);
    private final String passenger = "QA " + lastName;
    private WebDriver driver;
    private WebDriverWait wait;
    private boolean submitted;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.ignoring(StaleElementReferenceException.class);
    }

    @Test
    void shouldDisplayUserItinerary() {
        login();
        createBooking();
        openItinerary();

        assertEquals("Itinerary", visible(By.tagName("h1")).getText().trim());
        List<WebElement> matches = matchingBoxes();
        assertEquals(1, matches.size(),
                "FT-007 : une seule réservation attendue pour " + passenger);
        String ticket = ticketText(matches.get(0));
        assertAll("FT-007 : trajet du passager " + passenger,
                () -> assertTrue(ticket.contains("leaves Denver"), "Départ Denver absent"),
                () -> assertTrue(ticket.contains("for London"), "Destination London absente"),
                () -> assertTrue(ticket.contains("Flight Details:"), "Détails du vol absents"));
        assertTrue(bodyText().contains("Total Charge:"), "Montant total absent");
        System.out.println("FT-007 : itinéraire vérifié pour " + passenger + " (Denver - London).");
    }

    private void login() {
        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");
        assertTrue(username != null && !username.isBlank(), "WEBTOURS_USERNAME manquant");
        assertTrue(password != null && !password.isBlank(), "WEBTOURS_PASSWORD manquant");
        driver.get(BASE_URL);
        frame("navbar");
        fill("username", username);
        fill("password", password);
        clickImage("login");
        frame("info");
        wait.until(d -> bodyText().contains("Welcome, " + username
                + ", to the Web Tours reservation pages."));
    }

    // Préparation du scénario dans la même session, indépendamment de FT-006 et FT-008.
    private void createBooking() {
        navigate("search");
        new Select(visible(By.name("depart"))).selectByVisibleText("Denver");
        new Select(visible(By.name("arrive"))).selectByVisibleText("London");
        fill("numPassengers", "1");
        visible(By.cssSelector("input[name='seatType'][value='Coach']")).click();
        visible(By.cssSelector("input[name='seatPref'][value='None']")).click();
        clickImage("findFlights");
        WebElement flight = visible(By.cssSelector("input[type='radio'][name='outboundFlight']"));
        flight.click();
        assertTrue(flight.isSelected(), "Sélection du vol impossible");
        clickImage("reserveFlights");
        awaitTitle("Flight Reservation");
        fill("firstName", "QA");
        fill("lastName", lastName);
        fill("address1", "10 Test Street");
        fill("address2", "Test City");
        fill("pass1", passenger);
        fill("creditCard", "1234567890123456"); // Données fictives WebTours
        fill("expDate", "12/30");
        WebElement save = visible(By.name("saveCC"));
        if (save.isSelected()) save.click();
        assertFalse(save.isSelected(), "La carte fictive ne doit pas être enregistrée");
        assertEquals(passenger, visible(By.name("pass1")).getDomProperty("value"),
                "Nom du passager modifié ou tronqué");
        System.out.println("FT-007 : création de la réservation pour " + passenger);
        clickImage("buyFlights");
        submitted = true;
        frame("info");
        awaitTitle("Reservation Made!");
        String invoice = bodyText();
        assertTrue(invoice.contains("Thank you for booking through Web Tours.")
                && invoice.contains("Invoice") && invoice.contains("Denver to London"),
                "Confirmation Denver - London incomplète");
    }

    private void openItinerary() {
        navigate("itinerary");
        awaitTitle("Flights List");
        wait.until(d -> !d.findElements(BOXES).isEmpty()
                || bodyText().contains("No flights have been reserved."));
    }

    private WebElement row(WebElement box) {
        return box.findElement(By.xpath("./ancestor::tr[1]"));
    }

    private String ticketText(WebElement box) {
        WebElement first = row(box);
        List<WebElement> next = first.findElements(By.xpath("./following-sibling::tr[1]"));
        String text = first.getText();
        if (!next.isEmpty() && next.get(0).findElements(BOXES).isEmpty()) {
            text += " " + next.get(0).getText();
        }
        return normalize(text);
    }

    private String normalize(String text) {
        return text.replace('\u00a0', ' ').replaceAll("\\s+", " ").trim();
    }

    private List<WebElement> matchingBoxes() {
        List<WebElement> found = new ArrayList<>();
        for (WebElement box : driver.findElements(BOXES)) {
            String nameRow = normalize(row(box).getText());
            if (nameRow.matches(".*\\b" + passenger + "\\b.*")) found.add(box);
        }
        return found;
    }

    private void cleanupBooking() {
        openItinerary();
        List<WebElement> matches = matchingBoxes();
        assertEquals(1, matches.size(), "Nettoyage suspendu : vérifier manuellement " + passenger);
        WebElement target = matches.get(0);
        String text = ticketText(target);
        assertTrue(text.contains("Denver") && text.contains("London"),
                "Nettoyage suspendu : trajet inattendu pour " + passenger);
        int before = driver.findElements(BOXES).size();
        if (!target.isSelected()) target.click();
        assertTrue(target.isSelected(), "Sélection impossible");
        for (WebElement box : driver.findElements(BOXES)) {
            if (!box.equals(target)) {
                assertFalse(box.isSelected(), "Nettoyage suspendu : autre réservation cochée");
            }
        }
        clickImage("removeFlights");
        wait.until(ExpectedConditions.stalenessOf(target));
        frame("info");
        awaitTitle("Flights List");
        wait.until(d -> !d.findElements(BOXES).isEmpty()
                || bodyText().contains("No flights have been reserved.")
                || bodyText().contains("Unfortunately, we could not delete"));
        assertFalse(bodyText().contains("Unfortunately, we could not delete"),
                "Erreur WebTours pendant le nettoyage");
        assertEquals(before - 1, driver.findElements(BOXES).size(), "Nombre de réservations inattendu");
        assertTrue(matchingBoxes().isEmpty(), "Réservation de test encore présente");
        System.out.println("FT-007 : réservation de test retirée pour " + passenger);
    }

    private void navigate(String page) {
        frame("navbar");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href='welcome.pl?page=" + page + "']"))).click();
        frame("info");
    }

    private void frame(String name) {
        driver.switchTo().defaultContent();
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.name("body")));
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.name(name)));
    }

    private void awaitTitle(String title) {
        wait.until(d -> title.equals(((JavascriptExecutor) d).executeScript("return document.title;")));
    }

    private String bodyText() {
        return normalize(driver.findElement(By.tagName("body")).getText());
    }

    private WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    private void fill(String name, String value) {
        WebElement input = visible(By.name(name));
        input.clear();
        input.sendKeys(value);
    }

    private void clickImage(String name) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[type='image'][name='" + name + "']"))).click();
    }

    @AfterEach
    void tearDown() {
        if (driver == null) return;
        try {
            if (submitted) cleanupBooking();
        } finally {
            driver.quit();
        }
    }
}
