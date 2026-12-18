package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By EMAIL = By.name("email");
    private static final By PASSWORD = By.name("password");
    private static final By CONFIRM = By.name("confirmPassword");
    private static final By SUBMIT = By.cssSelector("button[type='submit'], input[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    public void register(String username, String email, String password, String confirm) {
        type(USERNAME, username);
        type(EMAIL, email);
        type(PASSWORD, password);
        type(CONFIRM, confirm);
        clickAndWaitForReload(SUBMIT);
    }
}