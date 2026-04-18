package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage extends BasePage {

    WebDriver driver;

    /**
     * Web Elements - Juice Shop Products (/#/search)
     */
    By productCards = By.cssSelector("mat-card.mat-card");
    By addToBasketButtons = By.cssSelector("button[aria-label='Add to Basket']");
    By productName = By.cssSelector("div.item-name");
    By snackBar = By.cssSelector(".mat-mdc-snack-bar-label, .mdc-snackbar__label, simple-snack-bar span, .mat-simple-snackbar span");
    By paginatorNext = By.cssSelector("button.mat-paginator-navigation-next");

    public ProductPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Step("Navigate to products page")
    public void navigateToProducts() {
        navigateTo("/search");
    }

    @Step("Get number of products displayed")
    public int getProductCount() {
        List<WebElement> products = driver.findElements(productCards);
        return products.size();
    }

    @Step("Add product to basket by index: {index}")
    public void addToBasketByIndex(int index) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(addToBasketButtons));
        List<WebElement> buttons = driver.findElements(addToBasketButtons);
        if (index < buttons.size()) {
            buttons.get(index).click();
        }
    }

    @Step("Add first product to basket")
    public void addFirstProductToBasket() {
        addToBasketByIndex(0);
    }

    @Step("Add second product to basket")
    public void addSecondProductToBasket() {
        addToBasketByIndex(1);
    }

    @Step("Add third product to basket")
    public void addThirdProductToBasket() {
        addToBasketByIndex(2);
    }

    @Step("Wait for snackbar confirmation")
    public boolean waitForAddConfirmation() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.visibilityOfElementLocated(snackBar));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get snackbar message")
    public String getSnackBarMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(snackBar));
        return find(snackBar).getText();
    }

    @Step("Wait for snackbar to disappear")
    public void waitForSnackBarToDisappear() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(8));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(snackBar));
        } catch (Exception ignored) {}
    }

    @Step("Click on product by name: {name}")
    public void clickProductByName(String name) {
        By product = By.xpath("//div[contains(@class,'item-name') and contains(text(),'" + name + "')]");
        click(product);
    }

    @Step("Get product names")
    public List<String> getProductNames() {
        List<WebElement> names = driver.findElements(productName);
        return names.stream().map(WebElement::getText).toList();
    }
}
