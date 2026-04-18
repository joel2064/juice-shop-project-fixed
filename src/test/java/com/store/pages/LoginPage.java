package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BasePage {

    WebDriver driver;

    /**
     * Web Elements - Juice Shop Login Page (/#/login)
     */
    By inputEmail = By.id("email");
    By inputPassword = By.id("password");
    By buttonLogin = By.id("loginButton");
    By errorMessage = By.cssSelector(".error");
    By linkForgotPassword = By.cssSelector("a[href='#/forgot-password']");
    By linkRegister = By.cssSelector("a[href='#/register']");
    By errorEmailRequired = By.cssSelector("mat-error");

    public LoginPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Step("Navigate to login page")
    public void navigateToLogin() {
        navigateTo("/login");
    }

    @Step("Fill out the login form with credentials")
    public void fillOutForm(String email, String password) {
        type(inputEmail, email);
        type(inputPassword, password);
    }

    @Step("Fill out the login form with data provider")
    public void fillOutFormWithDataProvider(String email, String password) {
        type(inputEmail, email);
        type(inputPassword, password);
    }

    @Step("Leave login form fields blank and trigger validation")
    public void leaveFieldsBlank() {
        click(inputEmail);
        click(inputPassword);
        click(inputEmail);
    }

    @Step("Click on the login button")
    public void clickLogin() {
        click(buttonLogin);
    }

    @Step("Click on forgot password link")
    public void clickForgotPassword() {
        click(linkForgotPassword);
    }

    @Step("Click on register link")
    public void clickRegisterLink() {
        click(linkRegister);
    }

    @Step("Get login error message")
    public String getLoginErrorMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage));
        return find(errorMessage).getText();
    }

    @Step("Check if login error message is displayed")
    public boolean isLoginErrorMessageDisplayed() {
        return isDisplayedElement(errorMessage);
    }

    @Step("Check if email error is displayed")
    public boolean isEmailErrorDisplayed() {
        return isElementPresent(errorEmailRequired);
    }

    @Step("Get email error message")
    public String getEmailErrorMessage() {
        return text(errorEmailRequired);
    }

    @Step("Check if login button is enabled")
    public boolean isLoginButtonEnabled() {
        return find(buttonLogin).isEnabled();
    }
}
