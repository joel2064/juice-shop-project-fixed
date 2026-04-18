package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ForgotPasswordPage extends BasePage {

    WebDriver driver;

    /**
     * Web Elements - Juice Shop Forgot Password (/#/forgot-password)
     */
    By inputEmail = By.id("email");
    By selectSecurityQuestion = By.id("securityQuestion");
    By inputSecurityAnswer = By.id("securityAnswer");
    By inputNewPassword = By.id("newPassword");
    By inputRepeatPassword = By.id("newPasswordRepeat");
    By buttonReset = By.id("resetButton");
    By snackBar = By.cssSelector(".mat-mdc-snack-bar-label, .mdc-snackbar__label, simple-snack-bar span, .mat-simple-snackbar span");
    By errorMessage = By.cssSelector(".error, mat-error");

    public ForgotPasswordPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Step("Navigate to forgot password page")
    public void navigateToForgotPassword() {
        navigateTo("/forgot-password");
    }

    @Step("Enter email for password recovery: {email}")
    public void enterEmail(String email) {
        type(inputEmail, email);
    }

    @Step("Enter security answer: {answer}")
    public void enterSecurityAnswer(String answer) {
        type(inputSecurityAnswer, answer);
    }

    @Step("Enter new password: {password}")
    public void enterNewPassword(String password) {
        type(inputNewPassword, password);
    }

    @Step("Enter repeat new password: {password}")
    public void enterRepeatPassword(String password) {
        type(inputRepeatPassword, password);
    }

    @Step("Click reset password button")
    public void clickReset() {
        click(buttonReset);
    }

    @Step("Complete forgot password flow")
    public void completePasswordReset(String email, String answer, String newPassword) {
        enterEmail(email);
        // Wait for security question to load
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(inputSecurityAnswer));
        } catch (Exception ignored) {}
        enterSecurityAnswer(answer);
        enterNewPassword(newPassword);
        enterRepeatPassword(newPassword);
        clickReset();
    }

    @Step("Get recovery result message")
    public String getResultMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(snackBar));
        return text(snackBar);
    }

    @Step("Check if result message is displayed")
    public boolean isResultMessageDisplayed() {
        return isDisplayedElement(snackBar);
    }

    @Step("Check if reset button is enabled")
    public boolean isResetButtonEnabled() {
        return find(buttonReset).isEnabled();
    }
}
