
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
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WebToursLoginFormTest {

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
    void shouldDisplayLoginForm() {

        // 1. Ouvrir WebTours
        driver.get(BASE_URL);

        // 2. Accéder à la frame body
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("body")
                )
        );

        // 3. Accéder à la frame navbar
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.name("navbar")
                )
        );

        // 4. Vérifier le champ username
        WebElement username = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("username")
                )
        );

        assertTrue(username.isDisplayed());
        assertEquals("14", username.getAttribute("maxlength"));

        // 5. Vérifier le champ password
        WebElement password = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.name("password")
                )
        );

        assertTrue(password.isDisplayed());
        assertEquals("password", password.getAttribute("type"));

        // 6. Vérifier le bouton Login
        WebElement loginButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "input[type='image'][name='login']"
                        )
                )
        );

        assertTrue(loginButton.isDisplayed());

        System.out.println(
                "FT-002 : Formulaire de connexion affiché correctement."
        );
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}
