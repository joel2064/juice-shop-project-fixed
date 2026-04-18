package com.store.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartPage2 extends BasePage {

    WebDriver driver;

    By cartRows = By.cssSelector("mat-row");
    By checkoutButton = By.id("checkoutButton");

    public CartPage2(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    @Step("Navigate to basket")
    public void navigateToCart() {
        navigateTo("/basket");
        try { Thread.sleep(1500); } catch (Exception ignored) {}
    }

    @Step("Get number of items in cart")
    public int getCartItemCount() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(cartRows));
            return driver.findElements(cartRows).size();
        } catch (Exception e) {
            return 0;
        }
    }

    @Step("Remove first item from cart via JavaScript")
    public void removeFirstItem() {
        // Buscar en TODA la pagina cualquier boton con icono delete
        ((JavascriptExecutor) driver).executeScript(
            "let allBtns = document.querySelectorAll('button');" +
            "for(let b of allBtns) {" +
            "  let icon = b.querySelector('mat-icon, .mat-icon');" +
            "  if(icon && icon.textContent.trim() === 'delete') {" +
            "    b.click(); return true;" +
            "  }" +
            "}" +
            "return false;"
        );
        try { Thread.sleep(1500); } catch (Exception ignored) {}
    }

    @Step("Increase quantity of first item via JavaScript")
    public void increaseFirstItemQuantity() {
        // Buscar en TODA la pagina cualquier boton con icono add/add_circle/plus
        ((JavascriptExecutor) driver).executeScript(
            "let allBtns = document.querySelectorAll('button');" +
            "for(let b of allBtns) {" +
            "  let icon = b.querySelector('mat-icon, .mat-icon');" +
            "  if(icon) {" +
            "    let txt = icon.textContent.trim();" +
            "    if(txt === 'add' || txt === 'add_circle' || txt === 'exposure_plus_1') {" +
            "      b.click(); return true;" +
            "    }" +
            "  }" +
            "}" +
            "return false;"
        );
        try { Thread.sleep(1500); } catch (Exception ignored) {}
    }

    @Step("Get quantity of first item")
    public String getFirstItemQuantity() {
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                "let rows = document.querySelectorAll('mat-row');" +
                "if(rows.length > 0) {" +
                "  let spans = rows[0].querySelectorAll('span');" +
                "  for(let s of spans) {" +
                "    let val = s.textContent.trim();" +
                "    if(/^\\d+$/.test(val) && parseInt(val) < 100) return val;" +
                "  }" +
                "}" +
                "return '1';"
            );
            return result != null ? result.toString() : "1";
        } catch (Exception e) {
            return "1";
        }
    }

    @Step("Click checkout button")
    public void clickCheckout() {
        click(checkoutButton);
    }
}
