package com.store.pages;

import com.store.utils.AllureUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage extends BasePage {

    WebDriver driver;

    By imgLogo = By.cssSelector("img.logo");
    By btnAccount = By.id("navbarAccount");
    By menuLogin = By.id("navbarLoginButton");
    By menuLogout = By.id("navbarLogoutButton");
    By btnCart = By.cssSelector("button[aria-label='Show the shopping cart']");
    By userEmail = By.cssSelector("button[aria-label='Go to user profile'] span");

    public HomePage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Step("Verify logo is displayed")
    public boolean verifyLogoIsDisplayed() {
        return isDisplayedElement(imgLogo);
    }

    @Step("Verify logo is displayed with ScreenShot")
    public void verifyLogoIsDisplayedWithScreenShot() {
        find(imgLogo).isDisplayed();
        AllureUtils.takeScreenshot(driver, "HomePage - Logo Displayed");
    }

    @Step("Click on Account menu")
    public void clickAccountMenu() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(btnAccount));
        click(btnAccount);
        try { Thread.sleep(500); } catch (Exception ignored) {}
    }

    @Step("Click on Login link from account menu")
    public void clickLogin() {
        clickAccountMenu();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(menuLogin));
        click(menuLogin);
    }

    @Step("Click on Logout from account menu")
    public void clickLogout() {
        clickAccountMenu();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(menuLogout));
        click(menuLogout);
    }

    @Step("Navigate to register page")
    public void clickRegister() {
        navigateTo("/register");
    }

    @Step("Click on shopping cart")
    public void clickShoppingCart() {
        click(btnCart);
    }

    @Step("Verify user is logged in")
    public boolean isUserLoggedIn() {
        try {
            clickAccountMenu();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            boolean logoutVisible = wait.until(
                ExpectedConditions.visibilityOfElementLocated(menuLogout)
            ).isDisplayed();
            // Cerrar menu
            closeOverlay();
            return logoutVisible;
        } catch (Exception e) {
            closeOverlay();
            return false;
        }
    }

    private void closeOverlay() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                "document.querySelector('.cdk-overlay-backdrop')?.click();"
            );
            Thread.sleep(300);
        } catch (Exception ignored) {}
    }
}
