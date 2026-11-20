
package com.ipsas.webtours.tests;

import java.time.Duration;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WebToursInvalidLoginTest {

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
    void shouldRejectInvalidPassword() {

        // 1. Récupérer le username du compte de test
        String username = System.getenv("WEBTOURS_USERNAME");

        assertTrue(
                username != null && !username.isBlank(),
                "WEBTOURS_USERNAME est manquant."
        );

        // 2. Définir un mot de passe volontairement incorrect
        String invalidPassword = "WrongPass26";

        // 3. Ouvrir WebTours
        driver.get(BASE_URL);

        // 4. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 5. Accéder à la frame navbar
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 6. Saisir le username
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        );

        usernameField.sendKeys(username);

        // 7. Saisir le mauvais mot de passe
        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("password")
                )
        );

        passwordField.sendKeys(invalidPassword);

        // 8. Cliquer sur Login
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "input[type='image'][name='login']"
                        )
                )
        );

        loginButton.click();

        // 9. Revenir au document principal
        driver.switchTo().defaultContent();

        // 10. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 11. Accéder à la frame info
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 12. Vérifier le titre de la page d'erreur
        String actualTitle = wait.until(d -> {

            Object title = ((JavascriptExecutor) d)
                    .executeScript("return document.title;");

            if (title == null) {
                return null;
            }

            String value = title.toString();

            return value.contains(
                    "Web Tours Error - Incorrect Password"
            ) ? value : null;
        });

        assertEquals(
                "Web Tours Error - Incorrect Password",
                actualTitle
        );

        // 13. Vérifier le message d'erreur
        String expectedMessage =
                "The username/password combination you've entered is invalid.";

        WebElement errorBody = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        String actualMessage = errorBody.getText();

        assertTrue(
                actualMessage.contains(expectedMessage),
                "Le message de refus de connexion est absent."
        );

        System.out.println(
                "ET-001 : Connexion invalide correctement refusée."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
