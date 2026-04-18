package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CheckoutPage extends BasePage {

    WebDriver driver;

    /**
     * Web Elements - Address Selection (/#/address/select)
     */
    By btnAddNewAddress = By.cssSelector("button[aria-label='Add a new address']");
    By inputCountry = By.cssSelector("input[data-placeholder='Please provide a country.'], #mat-input-1");
    By inputName = By.cssSelector("input[data-placeholder='Please provide a name.'], #mat-input-2");
    By inputMobile = By.cssSelector("input[data-placeholder='Please provide a mobile number.'], #mat-input-3");
    By inputZip = By.cssSelector("input[data-placeholder='Please provide a ZIP code.'], #mat-input-4");
    By inputAddress = By.cssSelector("textarea[data-placeholder='Please provide an address.'], #address");
    By inputCity = By.cssSelector("input[data-placeholder='Please provide a city.'], #mat-input-6");
    By inputState = By.cssSelector("input[data-placeholder='Please provide a state.'], #mat-input-7");
    By btnSubmitAddress = By.id("submitButton");
    By addressRadio = By.cssSelector("mat-radio-button");
    By btnSelectAddress = By.cssSelector("button[aria-label='Proceed to payment selection']");

    /**
     * Web Elements - Delivery Method (/#/delivery-method)
     */
    By deliveryRadio = By.cssSelector("mat-radio-button");
    By btnContinueDelivery = By.cssSelector("button[aria-label='Proceed to delivery method selection']");

    /**
     * Web Elements - Payment (/#/payment/shop)
     */
    By btnAddNewCard = By.cssSelector("mat-expansion-panel-header");
    By inputCardName = By.cssSelector("input[aria-label='Name *'], #mat-input-8");
    By inputCardNumber = By.cssSelector("input[aria-label='Card Number *'], #mat-input-9");
    By selectMonth = By.id("mat-input-10");
    By selectYear = By.id("mat-input-11");
    By btnSubmitCard = By.id("submitButton");
    By paymentRadio = By.cssSelector("mat-radio-button");
    By btnContinuePayment = By.cssSelector("button[aria-label='Proceed to review']");

    /**
     * Web Elements - Order Summary (/#/order-summary)
     */
    By btnPlaceOrder = By.cssSelector("button[aria-label='Complete your purchase']");

    /**
     * Web Elements - Order Completion
     */
    By orderConfirmation = By.cssSelector(".confirmation, .order-completion");
    By orderConfirmationHeading = By.cssSelector("h1.confirmation, mat-card .heading");
    By btnContinueShopping = By.cssSelector("button[aria-label='Continue Shopping']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    // ==================== ADDRESS STEP ====================

    @Step("Add new address")
    public void addNewAddress(String country, String name, String mobile, String zip, String address, String city, String state) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Click Add New Address
        wait.until(ExpectedConditions.elementToBeClickable(btnAddNewAddress));
        click(btnAddNewAddress);

        // Fill form
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputCountry));
        type(inputCountry, country);
        type(inputName, name);
        type(inputMobile, mobile);
        type(inputZip, zip);
        type(inputAddress, address);
        type(inputCity, city);
        type(inputState, state);

        click(btnSubmitAddress);
    }

    @Step("Select first address and continue")
    public void selectFirstAddressAndContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(addressRadio));
        List<WebElement> radios = driver.findElements(addressRadio);
        if (!radios.isEmpty()) {
            radios.get(0).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(btnSelectAddress));
        click(btnSelectAddress);
    }

    // ==================== DELIVERY STEP ====================

    @Step("Select first delivery method and continue")
    public void selectDeliveryAndContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(deliveryRadio));
        List<WebElement> radios = driver.findElements(deliveryRadio);
        if (!radios.isEmpty()) {
            radios.get(0).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(btnContinueDelivery));
        click(btnContinueDelivery);
    }

    // ==================== PAYMENT STEP ====================

    @Step("Add new payment card")
    public void addNewCard(String name, String cardNumber, String month, String year) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Expand card panel
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btnAddNewCard));
            click(btnAddNewCard);
        } catch (Exception ignored) {}

        wait.until(ExpectedConditions.visibilityOfElementLocated(inputCardName));
        type(inputCardName, name);
        type(inputCardNumber, cardNumber);
        type(selectMonth, month);
        type(selectYear, year);

        click(btnSubmitCard);
    }

    @Step("Select first payment method and continue")
    public void selectPaymentAndContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.presenceOfElementLocated(paymentRadio));
        List<WebElement> radios = driver.findElements(paymentRadio);
        if (!radios.isEmpty()) {
            radios.get(0).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(btnContinuePayment));
        click(btnContinuePayment);
    }

    // ==================== ORDER SUMMARY STEP ====================

    @Step("Place order")
    public void placeOrder() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(btnPlaceOrder));
        click(btnPlaceOrder);
    }

    // ==================== ORDER COMPLETION ====================

    @Step("Verify order completed successfully")
    public boolean isOrderCompleted() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(orderConfirmation),
                ExpectedConditions.urlContains("order-completion")
            ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get order confirmation message")
    public String getOrderConfirmationMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(orderConfirmationHeading));
        return text(orderConfirmationHeading);
    }

    // ==================== FULL CHECKOUT ====================

    @Step("Complete full checkout process for new user")
    public void completeFullCheckout() {
        // Address
        addNewAddress("Peru", "Test User", "999888777", "15001",
                "Av. Test 123", "Lima", "Lima");
        selectFirstAddressAndContinue();

        // Delivery
        selectDeliveryAndContinue();

        // Payment
        addNewCard("Test User", "4111111111111111", "1", "2080");
        selectPaymentAndContinue();

        // Place order
        placeOrder();
    }
}
