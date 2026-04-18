package com.store.pages;

import com.github.javafaker.Faker;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage extends BasePage {

    protected WebDriver driver;
    protected Faker faker;

    // Mensajes de validacion esperados en Juice Shop
    public static String SUCCESS_MESSAGE = "Registration completed successfully";
    public static String ERROR_EMAIL_REQUIRED = "Please provide an email address.";
    public static String ERROR_PASSWORD_REQUIRED = "Please provide a password.";
    public static String ERROR_REPEAT_REQUIRED = "Please repeat your password.";
    public static String ERROR_MISMATCH_PASSWORD = "Passwords do not match";
    public static String ERROR_PASSWORD_TOO_SHORT = "Needs to be at least";
    public static String ERROR_EMAIL_INVALID = "Email address is not valid.";
    public static String ERROR_EMAIL_ALREADY_EXISTS = "Email must be unique";

    /**
     * Web Elements - Juice Shop Register Page (/#/register)
     */
    By inputEmail = By.id("emailControl");
    By inputPassword = By.id("passwordControl");
    By inputRepeatPassword = By.id("repeatPasswordControl");
    By selectSecurityQuestion = By.cssSelector("mat-select[name='securityQuestion']");
    By inputSecurityAnswer = By.id("securityAnswerControl");
    By buttonRegister = By.id("registerButton");

    // Error messages
    By errorEmail = By.cssSelector("mat-error");
    By errorPassword = By.cssSelector("#passwordControl ~ mat-error, mat-error");
    By errorRepeatPassword = By.cssSelector("#repeatPasswordControl ~ mat-error, mat-error");
    By errorGeneral = By.cssSelector(".error");

    // Snackbar de confirmacion
    By snackBar = By.cssSelector(".mat-mdc-snack-bar-label, .mdc-snackbar__label, simple-snack-bar span, .mat-simple-snackbar span");

    public RegisterPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        faker = new Faker();
    }

    @Step("Navigate to register page")
    public void navigateToRegister() {
        navigateTo("/register");
    }

    @Step("Fill out the form with fake data - happy path")
    public void fillOutFormWithFakeData() {
        String email = faker.internet().emailAddress();
        String password = "P@ssw0rd123!";
        type(inputEmail, email);
        type(inputPassword, password);
        type(inputRepeatPassword, password);
        selectSecurityQuestion("Mother's maiden name?");
        type(inputSecurityAnswer, faker.name().lastName());
        System.out.println("Email is: " + email + " And Password: " + password);
    }

    @Step("Fill out the form with specific data")
    public void fillOutFormWithData(String email, String password, String repeatPassword, String answer) {
        type(inputEmail, email);
        type(inputPassword, password);
        type(inputRepeatPassword, repeatPassword);
        selectSecurityQuestion("Mother's maiden name?");
        type(inputSecurityAnswer, answer);
    }

    @Step("Fill out the form leaving required fields empty and trigger validation")
    public void fillOutFormWithMissingRequiredFields() {
        // Click en cada campo y salir para activar validacion
        click(inputEmail);
        click(inputPassword);
        click(inputRepeatPassword);
        click(inputEmail); // volver para que los errores se muestren
    }

    @Step("Fill out the form with invalid email format")
    public void fillOutFormWithInvalidEmail() {
        String password = "P@ssw0rd123!";
        type(inputEmail, "invalid-email-format");
        type(inputPassword, password);
        type(inputRepeatPassword, password);
        selectSecurityQuestion("Mother's maiden name?");
        type(inputSecurityAnswer, faker.name().lastName());
    }

    @Step("Fill out the form with weak password")
    public void fillOutFormWithWeakPassword() {
        String email = faker.internet().emailAddress();
        String weakPassword = "12";
        type(inputEmail, email);
        type(inputPassword, weakPassword);
        type(inputRepeatPassword, weakPassword);
        // Click en otro campo para activar validacion
        click(inputEmail);
    }

    @Step("Fill out the form with mismatch password")
    public void fillOutFormMisMatchPassword() {
        String email = faker.internet().emailAddress();
        type(inputEmail, email);
        type(inputPassword, "P@ssw0rd123!");
        type(inputRepeatPassword, "DifferentPass456!");
        selectSecurityQuestion("Mother's maiden name?");
        type(inputSecurityAnswer, faker.name().lastName());
        // Click en otro campo para activar error
        click(inputEmail);
    }

    @Step("Fill out the form with duplicate email")
    public void fillOutFormWithDuplicateEmail(String existingEmail) {
        String password = "P@ssw0rd123!";
        type(inputEmail, existingEmail);
        type(inputPassword, password);
        type(inputRepeatPassword, password);
        selectSecurityQuestion("Mother's maiden name?");
        type(inputSecurityAnswer, faker.name().lastName());
    }

    @Step("Select security question: {question}")
    public void selectSecurityQuestion(String question) {
        click(selectSecurityQuestion);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        // Usar CSS selector por indice para evitar problemas con apostrofos en XPath
        By optionLocator = By.cssSelector("mat-option");
        wait.until(ExpectedConditions.visibilityOfElementLocated(optionLocator));
        // Seleccionar la primera opcion disponible
        click(optionLocator);
    }

    @Step("Click on register button")
    public void clickRegister() {
        click(buttonRegister);
    }

    @Step("Check if register button is enabled")
    public boolean isRegisterButtonEnabled() {
        return find(buttonRegister).isEnabled();
    }

    @Step("Verify success snackbar message")
    public String verifyMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(snackBar));
        return text(snackBar);
    }

    @Step("Check if success message is displayed")
    public boolean isSuccessMessageDisplayed() {
        return isDisplayedElement(snackBar);
    }

    @Step("Verify any error message is displayed")
    public boolean isAnyErrorDisplayed() {
        return isElementPresent(errorEmail) || isElementPresent(errorGeneral);
    }

    @Step("Get email error message")
    public String getEmailError() {
        return text(errorEmail);
    }

    @Step("Get password error message")
    public String getPasswordError() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        // Click password field and leave to trigger error
        By passwordError = By.xpath("//mat-error[contains(text(),'Needs to be') or contains(text(),'provide a password')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordError));
        return find(passwordError).getText();
    }

    @Step("Check if password error is displayed")
    public boolean isPasswordErrorDisplayed() {
        return isElementPresent(By.xpath("//mat-error[contains(text(),'Needs to be') or contains(text(),'provide a password')]"));
    }

    @Step("Check if repeat password error is displayed")
    public boolean isRepeatPasswordErrorDisplayed() {
        return isElementPresent(By.xpath("//mat-error[contains(text(),'match') or contains(text(),'repeat')]"));
    }

    @Step("Get repeat password error")
    public String getRepeatPasswordError() {
        By rpError = By.xpath("//mat-error[contains(text(),'match') or contains(text(),'repeat')]");
        return text(rpError);
    }

    @Step("Get general error message")
    public String getGeneralError() {
        return text(errorGeneral);
    }

    @Step("Check if general error is displayed")
    public boolean isGeneralErrorDisplayed() {
        return isElementPresent(errorGeneral);
    }
}
