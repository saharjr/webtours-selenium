
package com.ipsas.webtours.tests;

import java.time.Duration;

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

import static org.junit.jupiter.api.Assertions.assertTrue;

public class WebToursLoginTest {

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
    void shouldLoginWithValidCredentials() {

        // 1. Récupérer les identifiants
        String username = System.getenv("WEBTOURS_USERNAME");
        String password = System.getenv("WEBTOURS_PASSWORD");

        assertTrue(
                username != null && !username.isBlank(),
                "La variable WEBTOURS_USERNAME est manquante."
        );

        assertTrue(
                password != null && !password.isBlank(),
                "La variable WEBTOURS_PASSWORD est manquante."
        );

        // WebTours limite le username et le password à 14 caractères.
        assertTrue(username.length() <= 14,
                "Le username dépasse 14 caractères.");

        assertTrue(password.length() <= 14,
                "Le password dépasse 14 caractères.");

        // 2. Ouvrir WebTours
        driver.get(BASE_URL);

        // 3. Accéder à la frame principale
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 4. Accéder à la frame de navigation
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 5. Saisir le username
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        );

        usernameField.sendKeys(username);

        // 6. Saisir le password
        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("password")
                )
        );

        passwordField.sendKeys(password);

        // 7. Cliquer sur Login
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='login']"
                        )
                )
        );

        loginButton.click();

        // 8. Revenir au contenu principal
        driver.switchTo().defaultContent();

        // 9. Accéder à la frame body après authentification
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 10. Accéder à la frame info
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 11. Vérifier le message de bienvenue réel
        String expectedMessage =
                "Welcome, " + username
                + ", to the Web Tours reservation pages.";

        boolean welcomeDisplayed = wait.until(driver ->
                driver.findElement(By.tagName("body"))
                        .getText()
                        .contains(expectedMessage)
        );

        assertTrue(
                welcomeDisplayed,
                "La connexion n'a pas abouti : message de bienvenue absent."
        );

        System.out.println(
                "FT-003 : Connexion réussie pour le compte de test."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
