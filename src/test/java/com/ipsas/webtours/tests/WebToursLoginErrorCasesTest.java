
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

import static org.junit.jupiter.api.Assertions.assertTrue;

public class WebToursLoginErrorCasesTest {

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
    void shouldRejectUnknownUsername() {

        // ET-002 : username inexistant
        verifyInvalidLogin(
                "unknownqa999",
                "WrongPass26"
        );

        System.out.println(
                "ET-002 : Username inexistant correctement refusé."
        );
    }

    @Test
    void shouldRejectEmptyCredentials() {

        // ET-003 : champs vides
        verifyInvalidLogin(
                "",
                ""
        );

        System.out.println(
                "ET-003 : Identifiants vides correctement refusés."
        );
    }

    private void verifyInvalidLogin(
            String username,
            String password) {

        // 1. Ouvrir WebTours
        driver.get(BASE_URL);

        // 2. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 3. Accéder à navbar
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 4. Récupérer le champ username
        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        );

        // 5. Saisir les valeurs uniquement si elles existent
        if (!username.isEmpty()) {
            usernameField.sendKeys(username);
        }

        WebElement passwordField =
                driver.findElement(By.name("password"));

        if (!password.isEmpty()) {
            passwordField.sendKeys(password);
        }

        // 6. Cliquer sur Login
        driver.findElement(
                By.cssSelector(
                        "input[type='image'][name='login']"
                )
        ).click();

        // 7. Revenir au document principal
        driver.switchTo().defaultContent();

        // 8. Accéder à body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 9. Accéder à la frame info
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("info")
                )
        );

        // 10. Vérifier le titre réel de la page
        String actualTitle = wait.until(d -> {

            Object title = ((JavascriptExecutor) d)
                    .executeScript("return document.title;");

            if (title == null) {
                return null;
            }

            String value = title.toString();

            return value.equals(
                    "Web Tours Error - Incorrect Password"
            ) ? value : null;
        });

        assertTrue(
                actualTitle.equals(
                        "Web Tours Error - Incorrect Password"
                ),
                "La page d'erreur attendue n'est pas affichée."
        );

        // 11. Vérifier le message
        WebElement errorBody = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("body")
                )
        );

        String errorMessage = errorBody.getText();

        assertTrue(
                errorMessage.contains(
                        "The username/password combination you've entered is invalid."
                ),
                "Le message d'erreur attendu est absent."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
